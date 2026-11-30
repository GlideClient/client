package me.eldodebug.soar.management.mods.impl;

import java.text.DecimalFormat;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Icons;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityHorse;

public class HorseStatsMod extends HUDMod {

	private DecimalFormat df = new DecimalFormat("0.0");
	
	public HorseStatsMod() {
		super(Icons.STATUS_24, TranslateText.HORSE_STATS, TranslateText.HORSE_STATS_DESCRIPTION, "", false);
	}
	
	@EventTarget
	public void onRender2D(EventNVG event) {
		String speed = "Speed: 0.0 b/s";
		String jump = "Jump: 0.0 Blocks";
		
		if(mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityHorse && mc.thePlayer != null) {
			
			EntityHorse horse = (EntityHorse) mc.objectMouseOver.entityHit;
			
			if(!mc.thePlayer.isRidingHorse()) {
				speed = "Speed: " + this.getHorseSpeedRounded(horse.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()) + " b/s";
				jump = "Jump: " + df.format(horse.getHorseJumpStrength() * 5.5) + " Blocks";
			}
		}
		
		this.drawBackground(95, 28);
		
		this.drawText(speed, 5.5F, 5.5F, 9, getHudFont(1));
		this.drawText(jump, 5.5F, 15.5F, 9, getHudFont(1));
		
		this.setWidth(95);
		this.setHeight(28);
	}
	
    private String getHorseSpeedRounded(double baseSpeed) {
    	
        final float factor = 43.1703703704f;
        
        float speed = (float) (baseSpeed * factor);
        
        return df.format(speed);
    }
}
