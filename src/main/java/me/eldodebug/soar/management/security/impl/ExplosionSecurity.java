package me.eldodebug.soar.management.security.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.security.SecurityFeature;
import net.minecraft.network.play.server.S27PacketExplosion;

public class ExplosionSecurity extends SecurityFeature {

	private boolean isInvalidMotion(float value) {
		return !Float.isFinite(value) || Math.abs(value) >= Byte.MAX_VALUE;
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		if (event.getPacket() instanceof S27PacketExplosion) {
			S27PacketExplosion explosion = (S27PacketExplosion) event.getPacket();

			float motionX = explosion.func_149149_c();
			float motionY = explosion.func_149144_d();
			float motionZ = explosion.func_149147_e();
			float strength = explosion.getStrength();

			if (isInvalidMotion(motionX) || isInvalidMotion(motionY) || isInvalidMotion(motionZ)
					|| !Float.isFinite(strength) || strength < 0.0F || strength > Byte.MAX_VALUE) {
				event.setCancelled(true);
			}
		}
	}
}
