package me.eldodebug.soar.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URL;

import javax.sound.sampled.*;

import me.eldodebug.soar.management.mods.impl.InternalSettingsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public class Sound {

	private Minecraft mc = Minecraft.getMinecraft();
	private Clip clip;

	public void loadClip(ResourceLocation location) throws Exception {
		close();
		Clip newClip = AudioSystem.getClip();
		try (InputStream raw = mc.getResourceManager().getResource(location).getInputStream();
				BufferedInputStream buffered = new BufferedInputStream(raw);
				AudioInputStream audioStream = AudioSystem.getAudioInputStream(buffered)) {
			newClip.open(audioStream);
		} catch (Exception e) {
			newClip.close();
			throw e;
		}
		clip = newClip;
	}

	public void loadClip(File file) throws Exception {
		close();
		Clip newClip = AudioSystem.getClip();
		try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(file)) {
			newClip.open(audioStream);
		} catch (Exception e) {
			newClip.close();
			throw e;
		}
		clip = newClip;
	}

	public void play() {
		if(clip != null) {
			clip.stop();
			clip.setFramePosition(0);
			clip.start();
		}
	}

	public void setVolume(float volume) {
		if(clip == null) {
			return;
		}

		FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
		float clamped = Math.max(volume, 0.0001F);
		float dB = (float) (Math.log(clamped) / Math.log(10.0) * 20.0);
		dB = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB));
		gainControl.setValue(dB);
	}

	public void close() {
		if(clip != null) {
			try {
				clip.stop();
				clip.close();
			} catch (Exception ignored) {}
			clip = null;
		}
	}

	public Clip getClip() {
		return clip;
	}

	public static void play(String location, boolean uiSound) {
		if(uiSound && !InternalSettingsMod.getInstance().getSoundsUISetting().isToggled()) return;
		URL diskPath = Sound.class.getClassLoader().getResource("assets/minecraft/" + location);
		if (diskPath != null) {
			try {
				Clip clip = AudioSystem.getClip();
				AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(diskPath);
				clip.open(audioInputStream);
				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						clip.close();
						try { audioInputStream.close(); } catch (Exception ignored) {}
					}
				});
				clip.start();
			} catch (Exception ignored) {}
		}
	}
}
