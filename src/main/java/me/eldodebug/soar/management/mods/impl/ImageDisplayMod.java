package me.eldodebug.soar.management.mods.impl;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

import javax.imageio.ImageIO;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventNVG;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ImageSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.nanovg.font.Icons;

public class ImageDisplayMod extends HUDMod {

	private NumberSetting radiusSetting = new NumberSetting(TranslateText.RADIUS, this, 6, 2, 64, true);
	private NumberSetting alphaSetting = new NumberSetting(TranslateText.ALPHA, this, 1.0F, 0.0F, 1.0F, false);
	private BooleanSetting shadowSetting = new BooleanSetting(TranslateText.SHADOW, this, false);
	private ImageSetting imageSetting = new ImageSetting(TranslateText.IMAGE, this);
	
	private volatile int imageWidth;
	private volatile int imageHeight;
	private volatile File loadedImage;
	private File prevImage;
	
	public ImageDisplayMod() {
		super(Icons.IMAGE_24, TranslateText.IMAGE_DISPLAY, TranslateText.IMAGE_DISPLAY_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		File currentImage = imageSetting.getImage();
		if(currentImage != null && !Objects.equals(prevImage, currentImage)) {
			prevImage = currentImage;
			final File target = currentImage;
			Thread loader = new Thread(() -> {
				try {
					BufferedImage decoded = ImageIO.read(target);
					if(decoded != null && Objects.equals(prevImage, target)) {
						imageWidth = decoded.getWidth();
						imageHeight = decoded.getHeight();
						loadedImage = target;
					}
				} catch (IOException e) {}
			}, "Glide-ImageDisplay-Loader");
			loader.setDaemon(true);
			loader.start();
		} else if(currentImage == null) {
			prevImage = null;
			loadedImage = null;
		}
		
		File toDraw = loadedImage;
		if(toDraw != null && imageWidth > 0 && imageHeight > 0) {
			
			int width = imageWidth;
			int height = imageHeight;
			
			if(width > 500 || height > 500) {
				
				if((width < 1000 || height < 1000)) {
					width = width / 2;
					height = height / 2;
				}
				
				if((width > 1000 || height > 1000)) {
					width = width / 3;
					height = height / 3;
				}
			}
			
			if(shadowSetting.isToggled()) {
				this.drawShadow(0, 0, width, height, radiusSetting.getValueFloat());
			}
			
			this.drawRoundedImage(toDraw, 0, 0, width, height, radiusSetting.getValueFloat(), alphaSetting.getValueFloat());
			
			this.setWidth(width);
			this.setHeight(height);
		}
	}
}
