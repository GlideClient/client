package me.eldodebug.soar.management.mods.impl;

import com.mojang.util.UUIDTypeAdapter;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventLocationSkin;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.nanovg.font.Icons;
import net.minecraft.util.ResourceLocation;

public class SkinProtectMod extends Mod {

	public SkinProtectMod() {
		super(Icons.PERSON_LOCK_24, TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false);
	}
	
	private static final ResourceLocation STEVE_SKIN = new ResourceLocation("textures/entity/steve.png");

	@EventTarget
	public void onLocationSkin(EventLocationSkin event) {
		if(mc.thePlayer == null || event.getPlayerInfo() == null || event.getPlayerInfo().getGameProfile() == null) {
			return;
		}
		
		String uuid = UUIDTypeAdapter.fromUUID(event.getPlayerInfo().getGameProfile().getId());
		String pUuid = UUIDTypeAdapter.fromUUID(mc.thePlayer.getGameProfile().getId());
		
		if(uuid.equals(pUuid)) {
			event.setCancelled(true);
			event.setSkin(STEVE_SKIN);
		}
	}
}
