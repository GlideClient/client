package me.eldodebug.soar.management.command.impl;

import me.eldodebug.soar.management.command.Command;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class ScreenshotCommand extends Command {

	public ScreenshotCommand() {
		super("screenshot");
	}

	@Override
	public void onCommand(String message) {
		mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.RED + "This command has been deprecated."));
		mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.WHITE + "Please use the screenshot notification or the screenshot viewer in the Glide Menu."));
	}
}
