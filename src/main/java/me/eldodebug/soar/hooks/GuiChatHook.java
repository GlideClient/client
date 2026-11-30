package me.eldodebug.soar.hooks;

import java.awt.Color;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import me.eldodebug.soar.management.mods.impl.ChatTranslateMod;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.Multithreading;
import me.eldodebug.soar.utils.mouse.MouseUtils;
import me.eldodebug.soar.utils.render.RenderUtils;
import me.eldodebug.soar.utils.translate.Translator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;

public class GuiChatHook {

	private static Minecraft mc = Minecraft.getMinecraft();
	private static boolean toggled = false;
	private static String translateTo = Translator.JAPANESE;
	
	public static void drawScreen(int mouseX, int mouseY, float partialTicks) {
		
		ScaledResolution sr = new ScaledResolution(mc);
		FontRenderer fr = mc.fontRendererObj;
		String isOn = toggled ? EnumChatFormatting.GREEN + "On" : EnumChatFormatting.RED + "Off";
		String translateText = "Translate: " + isOn;
		String toText = "To: " + translateTo;
		
		RenderUtils.drawRect(2, sr.getScaledHeight() - 30, fr.getStringWidth(translateText) + 5, 14, ColorUtils.getColorByInt(Integer.MIN_VALUE));
		fr.drawString(translateText, 5, sr.getScaledHeight() - 27, Color.WHITE.getRGB());
		
		RenderUtils.drawRect(2 + fr.getStringWidth(translateText) + 10, sr.getScaledHeight() - 30, fr.getStringWidth(toText) + 5, 14, ColorUtils.getColorByInt(Integer.MIN_VALUE));
		fr.drawString(toText, 2 + fr.getStringWidth(translateText) + 10 + 3, sr.getScaledHeight() - 27, Color.WHITE.getRGB());
	}
	
	public static void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		
		ScaledResolution sr = new ScaledResolution(mc);
		FontRenderer fr = mc.fontRendererObj;
		String isOn = toggled ? EnumChatFormatting.GREEN + "On" : EnumChatFormatting.RED + "Off";
		String translateText = "Translate: " + isOn;
		String toText = "To: " + translateTo;
		
		if(MouseUtils.isInside(mouseX, mouseY, 2, sr.getScaledHeight() - 30, fr.getStringWidth(translateText) + 5, 14) && mouseButton == 0) {
			toggled = !toggled;
		}
		
		if(MouseUtils.isInside(mouseX, mouseY, 2 + fr.getStringWidth(translateText) + 10, sr.getScaledHeight() - 30, fr.getStringWidth(toText) + 5, 14) && mouseButton == 0) {
			
			if(translateTo.equals(Translator.JAPANESE)) {
				translateTo = Translator.ENGLISH;
			} else if(translateTo.equals(Translator.ENGLISH)) {
				translateTo = Translator.CHINESE_TRADITIONAL;
			} else if(translateTo.equals(Translator.CHINESE_TRADITIONAL)) {
				translateTo = Translator.CHINESE_SIMPLIFIED;
			} else if(translateTo.equals(Translator.CHINESE_SIMPLIFIED)) {
				translateTo = Translator.JAPANESE;
			}
		}
	}
	
	private static final Set<String> AUTH_COMMANDS = new HashSet<>(Arrays.asList(
			"/login", "/l", "/register", "/reg", "/changepassword", "/changepw", "/unregister", "/auth"
	));
	private static final Set<String> TARGETED_DM_COMMANDS = new HashSet<>(Arrays.asList(
			"/msg", "/tell", "/w", "/whisper", "/pm", "/dm", "/m"
	));
	private static final Set<String> REPLY_DM_COMMANDS = new HashSet<>(Arrays.asList(
			"/r", "/reply"
	));

	private static void sendChatOnMainThread(String text) {
		mc.addScheduledTask(() -> {
			if (mc.ingameGUI != null) {
				mc.ingameGUI.getChatGUI().addToSentMessages(text);
			}
			if (mc.thePlayer != null) {
				mc.thePlayer.sendChatMessage(text);
			}
		});
	}

    public static void sendTranslatedMessage(String message) {
    	if (message == null) {
    		return;
    	}
    	String trimmed = message.trim();
    	if (trimmed.isEmpty() || trimmed.startsWith(".soarcmd")) {
    		sendChatOnMainThread(message);
    		return;
    	}

    	ChatTranslateMod mod = ChatTranslateMod.getInstance();
    	boolean translateCommands = mod != null && mod.getTranslateCommandsSetting().isToggled();
    	boolean translateDms = mod != null && mod.getTranslateDirectMessagesSetting().isToggled();

    	String prefix = "";
    	String bodyToTranslate = null;

    	if (trimmed.startsWith("/")) {
    		String[] parts = trimmed.split("\\s+", 3);
    		String cmd = parts[0].toLowerCase(Locale.ROOT);

    		// Never transmit authentication / password commands to third-party APIs
    		if (AUTH_COMMANDS.contains(cmd)) {
    			sendChatOnMainThread(message);
    			return;
    		}

    		if (TARGETED_DM_COMMANDS.contains(cmd)) {
    			if (translateDms && parts.length == 3 && !parts[2].isEmpty()) {
    				prefix = parts[0] + " " + parts[1] + " ";
    				bodyToTranslate = parts[2];
    			}
    		} else if (REPLY_DM_COMMANDS.contains(cmd)) {
    			if (translateDms) {
    				int firstSpace = trimmed.indexOf(' ');
    				if (firstSpace > 0 && firstSpace + 1 < trimmed.length()) {
    					prefix = trimmed.substring(0, firstSpace + 1);
    					bodyToTranslate = trimmed.substring(firstSpace + 1);
    				}
    			}
    		} else if (translateCommands) {
    			int firstSpace = trimmed.indexOf(' ');
    			if (firstSpace > 0 && firstSpace + 1 < trimmed.length()) {
    				prefix = trimmed.substring(0, firstSpace + 1);
    				bodyToTranslate = trimmed.substring(firstSpace + 1);
    			}
    		}
    	} else {
    		bodyToTranslate = message;
    	}

    	if (bodyToTranslate == null || bodyToTranslate.trim().isEmpty()) {
    		sendChatOnMainThread(message);
    		return;
    	}

    	final String finalPrefix = prefix;
    	final String finalBody = bodyToTranslate;
    	final String targetLang = translateTo;

    	Multithreading.runAsync(() -> {
    		String out = message;
    		try {
    			String translated = Translator.translate(finalBody, Translator.AUTO_DETECT, targetLang);
    			if (translated != null && !translated.isEmpty()) {
    				out = finalPrefix + translated;
    			}
    		} catch (Exception ignored) {}
    		sendChatOnMainThread(out);
    	});
    }

	public static boolean isToggled() {
		return toggled;
	}
}
