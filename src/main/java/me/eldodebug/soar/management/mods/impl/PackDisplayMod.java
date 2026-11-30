package me.eldodebug.soar.management.mods.impl;

import java.io.IOException;
import java.util.List;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDModule;
import com.glideclient.module.hud.HUDTextFont;
import com.glideclient.types.Size;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.injection.interfaces.IMixinMinecraft;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.event.impl.EventSwitchTexture;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.utils.ColorUtils;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.ResourceLocation;

public class PackDisplayMod extends HUDModule {

	private IResourcePack pack;
	private ResourceLocation currentPack;
	private final ResourcePackRepository resourcePackRepository = mc.getResourcePackRepository();
	private List<ResourcePackRepository.Entry> packs = resourcePackRepository.getRepositoryEntries();
	
	private BooleanSetting compactSetting = new BooleanSetting(TranslateText.COMPACT, this, false);
	private String packName;
	private float imageX, imageY, imageSize, textX, textY, imageRadius;
	
	public PackDisplayMod() {
		super(Icons.TEXT_BULLET_LIST_SQUARE_24, TranslateText.PACK_DISPLAY, TranslateText.PACK_DISPLAY_DESCRIPTION, "", false);
	}

	@Override
	public void onEnable() {
		super.onEnable();
		this.loadTexture();
	}
	
	@Override
	public void measure() {
		if(pack == null) {
			pack = this.getCurrentPack();
		}

		packName = ColorUtils.removeColorCode(pack.getPackName()).replace(".zip", "");
		
		float stringWidth = Glide.getInstance().getNanoVGManager().getTextWidth(packName, 9f, HUDTextFont.REGULAR.resolve());
		boolean compact = compactSetting.isToggled();
		imageSize = compact ? 12f : 30f;
		imageX = compact ? 5f : 4.5f;
		imageY = compact ? 3f : 4.5f;
		textX = compact ? 20.5f : 38f;
		textY = compact ? 5.5f : 7f;
		imageRadius = compact ? 2f : 4f;
		setSize(new Size((compact ? 24f : 44f) + stringWidth, compact ? 18f : 39f));
	}

	@Override
	protected void draw(HUDContext ctx) {
		ctx.style.drawBackground(ctx, element.bounds());
		ctx.renderer.drawRoundedImage(mc.getTextureManager().getTexture(currentPack).getGlTextureId(),
				element.bounds().x + imageX, element.bounds().y + imageY, imageSize, imageSize, imageRadius);
		ctx.style.drawText(ctx, element.bounds().x + textX, element.bounds().y + textY, packName, 9f, HUDTextFont.REGULAR);
	}
	
	@EventTarget
	public void onSwitchTexture(EventSwitchTexture event) {
		packs = resourcePackRepository.getRepositoryEntries();
		pack = this.getCurrentPack();
		this.loadTexture();
	}
	
	private void loadTexture() {
		DynamicTexture dynamicTexture;
		try {
			dynamicTexture = new DynamicTexture(getCurrentPack().getPackImage());
		} catch (Exception e) {
			try {
				dynamicTexture = new DynamicTexture(((IMixinMinecraft)mc).getMcDefaultResourcePack().getPackImage());
			} catch (IOException e1) {
				dynamicTexture = TextureUtil.missingTexture;
			}
		}
		
		this.currentPack = mc.getTextureManager().getDynamicTextureLocation("texturepackicon", dynamicTexture);
	}
	
	private IResourcePack getCurrentPack() {
		if (packs.size() > 0) {
			final IResourcePack last = packs.get(packs.size() - 1).getResourcePack();
			return last;
		}
		return ((IMixinMinecraft)mc).getMcDefaultResourcePack();
	}
}
