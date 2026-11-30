package me.eldodebug.soar.management.mods.impl;

import java.text.DecimalFormat;

import com.glideclient.module.hud.HUDContext;
import com.glideclient.module.hud.HUDModule;
import com.glideclient.module.hud.HUDTextFont;
import com.glideclient.types.Size;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.Icons;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityHorse;

public class HorseStatsMod extends HUDModule {

	private DecimalFormat df = new DecimalFormat("0.0");
	private String speed;
	private String jump;
	
	public HorseStatsMod() {
		super(Icons.STATUS_24, TranslateText.HORSE_STATS, TranslateText.HORSE_STATS_DESCRIPTION, "", false);
	}
	
	@Override
	public void measure() {
		speed = "Speed: 0.0 b/s";
		jump = "Jump: 0.0 Blocks";
		
		if(mc.objectMouseOver.entityHit instanceof EntityHorse) {
			
			EntityHorse horse = (EntityHorse) mc.objectMouseOver.entityHit;
			
			if(!mc.thePlayer.isRidingHorse()) {
				speed = "Speed: " + this.getHorseSpeedRounded(horse.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()) + " b/s";
				jump = "Jump: " + df.format(horse.getHorseJumpStrength() * 5.5) + " Blocks";
			}
		}
		
		setSize(new Size(95f, 28f));
	}

	@Override
	protected void draw(HUDContext ctx) {
		ctx.style.drawBackground(ctx, element.bounds());
		ctx.style.drawText(ctx, element.bounds().x + 5.5f, element.bounds().y + 5.5f, speed, 9f, HUDTextFont.REGULAR);
		ctx.style.drawText(ctx, element.bounds().x + 5.5f, element.bounds().y + 15.5f, jump, 9f, HUDTextFont.REGULAR);
	}
	
    private String getHorseSpeedRounded(double baseSpeed) {
    	
        final float factor = 43.1703703704f;
        
        float speed = (float) (baseSpeed * factor);
        
        return df.format(speed);
    }
}
