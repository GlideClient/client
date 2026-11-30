package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventFovUpdate;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.utils.PlayerUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class BowZoomMod extends Mod {

	private NumberSetting factorSetting = new NumberSetting(TranslateText.FACTOR, this, 5, 1, 15, true);
	private float lastFov = Float.NaN;
	
	public BowZoomMod() {
		super(Icons.ARROW_UP_RIGHT_24, TranslateText.BOW_ZOOM, TranslateText.BOW_ZOOM_DESCRIPTION, ModCategory.PLAYER, "", false);
	}

	@EventTarget
	public void onFovUpdate(EventFovUpdate event) {
		
		float base = 1.0F;
		EntityPlayer entity = event.getEntity();
		ItemStack item = entity.getItemInUse();
		int useDuration = entity.getItemInUseDuration();
		
		float bowFov = factorSetting.getValueFloat();
		
		if(item != null && item.getItem() == Items.bow) {
			int duration = (int) Math.min(useDuration, 20.0F);
			float modifier = PlayerUtils.MODIFIER_BY_TICK.get(duration);
			base -= modifier * bowFov;
			event.setFov(base);
		}

		float currentFov = event.getFov();
		if(Float.isNaN(lastFov) || Math.abs(currentFov - lastFov) > 0.001F) {
			lastFov = currentFov;
			mc.renderGlobal.setDisplayListEntitiesDirty();
		}
	}
}
