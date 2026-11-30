package me.eldodebug.soar.management.notification;

import java.awt.Color;
import java.io.File;
import java.util.Collections;
import java.util.List;

import org.lwjgl.input.Mouse;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.TimerUtils;
import me.eldodebug.soar.utils.animation.normal.Animation;
import me.eldodebug.soar.utils.animation.normal.Direction;
import me.eldodebug.soar.utils.animation.normal.easing.EaseBackIn;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import me.eldodebug.soar.utils.buffer.ScreenAlpha;
import me.eldodebug.soar.types.Size;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

public class Notification {

	private Animation animation;
	private String title, message;
	private NotificationType type;
	private TimerUtils timer;
	private File thumbnail;
	private ResourceLocation iconImage;
	private List<NotificationButton> buttons;

	private float cardX, cardY, cardWidth, cardHeight;
	private boolean buttonsVisible;
	private final Size bannerImageSize = new Size(0, 0);
	private boolean bannerSizeLoaded = false;
	private float cachedBannerHeight = 0.0F;

	private final SimpleAnimation yOffsetAnimation = new SimpleAnimation(0.0F);
	private boolean yOffsetInitialized = false;
	private final SimpleAnimation buttonExpandAnimation = new SimpleAnimation(0.0F);

	public Notification(TranslateText title, TranslateText message, NotificationType type) {
		this(title.getText(), message.getText(), type, null, null, Collections.emptyList());
	}

	public Notification(String title, String message, NotificationType type) {
		this(title, message, type, null, null, Collections.emptyList());
	}

	public Notification(String title, String message, NotificationType type, List<NotificationButton> buttons) {
		this(title, message, type, null, null, buttons);
	}

	public Notification(String title, String message, ResourceLocation iconImage) {
		this(title, message, NotificationType.INFO, null, iconImage, Collections.emptyList());
	}

	public Notification(String title, String message, NotificationType type, File thumbnail, List<NotificationButton> buttons) {
		this(title, message, type, thumbnail, null, buttons);
	}

	public Notification(String title, String message, NotificationType type, File thumbnail, ResourceLocation iconImage, List<NotificationButton> buttons) {
		this.title = title;
		this.message = message;
		this.type = type;
		this.thumbnail = thumbnail;
		this.iconImage = iconImage;
		this.buttons = buttons != null ? buttons : Collections.emptyList();
		this.timer = new TimerUtils();
	}

	private boolean shouldShowButtons() {
		return !buttons.isEmpty() && NotificationManager.isClickableGui(Minecraft.getMinecraft().currentScreen);
	}

	public void draw(ScreenAlpha screenAlpha, float targetOffsetY) {
		if (!yOffsetInitialized) {
			yOffsetAnimation.setValue(targetOffsetY);
			yOffsetInitialized = true;
		} else {
			yOffsetAnimation.setAnimation(targetOffsetY, 16);
		}

		buttonExpandAnimation.setAnimation(shouldShowButtons() ? 1.0F : 0.0F, 16);

		float offsetY = yOffsetAnimation.getValue();
		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
		screenAlpha.wrap(() -> drawNanoVG(nvg, offsetY), animation.getValueFloat());
	}

	public float getHeight() {
		float expand = buttonExpandAnimation.getValue();

		if (thumbnail != null) {
			float padding = 5.0F;
			float thumbWidth = 148.0F - (padding * 2.0F);
			float thumbHeight = thumbWidth * 9.0F / 16.0F;
			float footerHeight = expand * (4.0F + 16.0F);
			return padding + thumbHeight + footerHeight + padding;
		}

		if (iconImage != null) {
			if (cachedBannerHeight > 0.0F) {
				return cachedBannerHeight;
			}
			NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
			return computeBannerHeight(nvg, expand);
		}

		return 29.0F + expand * (16.0F + 6.0F);
	}

	private float getBannerImageHeight(NanoVGManager nvg, float imageWidth) {
		if (!bannerSizeLoaded && nvg != null) {
			nvg.getImageSize(iconImage, bannerImageSize);
			if (bannerImageSize.width > 0 && bannerImageSize.height > 0) {
				bannerSizeLoaded = true;
			}
		}
		if (bannerImageSize.width > 0 && bannerImageSize.height > 0) {
			return imageWidth * ((float) bannerImageSize.height / (float) bannerImageSize.width);
		}
		return imageWidth * 9.0F / 16.0F;
	}

	private float computeBannerHeight(NanoVGManager nvg, float expand) {
		float padding = 5.0F;
		float width = 148.0F;
		float imageWidth = width - (padding * 2.0F);
		float imageHeight = getBannerImageHeight(nvg, imageWidth);

		float contentHeight = padding + imageHeight;
		boolean hasTitle = title != null && !title.isEmpty();
		boolean hasMessage = message != null && !message.isEmpty();

		if (hasTitle) {
			contentHeight += 5.0F + 11.0F;
		}
		if (hasMessage) {
			contentHeight += (hasTitle ? 2.0F : 5.0F);
			float msgHeight = nvg != null ? nvg.getTextBoxHeight(message, 7.6F, Fonts.REGULAR, imageWidth) : 10.0F;
			contentHeight += Math.max(9.0F, msgHeight);
		}
		if (!buttons.isEmpty()) {
			contentHeight += expand * (4.0F + 16.0F);
		}
		return contentHeight + padding;
	}

	private void drawNanoVG(NanoVGManager nvg, float offsetY) {
		Minecraft mc = Minecraft.getMinecraft();
		ScaledResolution sr = new ScaledResolution(mc);
		Glide instance = Glide.getInstance();
		AccentColor currentColor = instance.getColorManager().getCurrentColor();

		boolean guiOpen = NotificationManager.isClickableGui(mc.currentScreen);
		int mouseX = -1;
		int mouseY = -1;
		if (guiOpen && mc.displayWidth > 0 && mc.displayHeight > 0) {
			mouseX = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
			mouseY = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;
		}

		buttonsVisible = guiOpen && !buttons.isEmpty();
		float expand = buttonExpandAnimation.getValue();

		if (thumbnail != null) {
			drawThumbnailNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY);
		} else if (iconImage != null) {
			drawBannerNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY);
		} else {
			drawStandardNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY);
		}

		boolean hovering = guiOpen
				&& mouseX >= cardX && mouseX <= cardX + cardWidth
				&& mouseY >= cardY && mouseY <= cardY + cardHeight;

		if (hovering && animation.getDirection() == Direction.FORWARDS) {
			timer.reset();
		} else if (timer.delay(3000)) {
			animation.setDirection(Direction.BACKWARDS);
		}
	}

	private void drawThumbnailNotification(NanoVGManager nvg, ScaledResolution sr, AccentColor currentColor, float offsetY, float expand, int mouseX, int mouseY) {
		float padding = 5.0F;
		float outerRadius = 9.0F;
		float innerRadius = outerRadius - padding;
		float width = 148.0F;
		float thumbWidth = width - (padding * 2.0F);
		float thumbHeight = thumbWidth * 9.0F / 16.0F;
		float buttonHeight = 16.0F;
		float footerHeight = expand * (4.0F + buttonHeight);
		float height = padding + thumbHeight + footerHeight + padding;

		float x = sr.getScaledWidth() - width - 8.0F;
		float y = sr.getScaledHeight() - height - 8.0F - offsetY;
		float slideOffset = (width + 16.0F) * (1.0F - animation.getValueFloat());

		this.cardX = x + slideOffset;
		this.cardY = y;
		this.cardWidth = width;
		this.cardHeight = height;

		nvg.save();
		nvg.translate(slideOffset, 0);

		nvg.drawShadow(x, y, width, height, outerRadius);
		nvg.drawGradientRoundedRect(
				x, y, width, height, outerRadius,
				ColorUtils.applyAlpha(currentColor.getColor1(), 220),
				ColorUtils.applyAlpha(currentColor.getColor2(), 220)
		);

		nvg.drawRoundedImage(thumbnail, x + padding, y + padding, thumbWidth, thumbHeight, innerRadius);

		if (expand > 0.02F && !buttons.isEmpty()) {
			nvg.save();
			nvg.scissor(x, y, width, height);
			float btnY = y + padding + thumbHeight + 4.0F - ((1.0F - expand) * 4.0F);
			drawButtons(nvg, x + padding, btnY, thumbWidth, buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY);
			nvg.restore();
		}

		nvg.restore();
	}

	private void drawBannerNotification(NanoVGManager nvg, ScaledResolution sr, AccentColor currentColor, float offsetY, float expand, int mouseX, int mouseY) {
		float padding = 5.0F;
		float outerRadius = 9.0F;
		float innerRadius = outerRadius - padding;
		float width = 148.0F;
		float imageWidth = width - (padding * 2.0F);
		float imageHeight = getBannerImageHeight(nvg, imageWidth);
		float buttonHeight = 16.0F;
		float height = computeBannerHeight(nvg, expand);
		this.cachedBannerHeight = height;

		float x = sr.getScaledWidth() - width - 8.0F;
		float y = sr.getScaledHeight() - height - 8.0F - offsetY;
		float slideOffset = (width + 16.0F) * (1.0F - animation.getValueFloat());

		this.cardX = x + slideOffset;
		this.cardY = y;
		this.cardWidth = width;
		this.cardHeight = height;

		nvg.save();
		nvg.translate(slideOffset, 0);

		nvg.drawShadow(x, y, width, height, outerRadius);
		nvg.drawGradientRoundedRect(
				x, y, width, height, outerRadius,
				ColorUtils.applyAlpha(currentColor.getColor1(), 220),
				ColorUtils.applyAlpha(currentColor.getColor2(), 220)
		);

		nvg.drawRoundedImage(iconImage, x + padding, y + padding, imageWidth, imageHeight, innerRadius);

		float cursorY = y + padding + imageHeight;
		boolean hasTitle = title != null && !title.isEmpty();
		boolean hasMessage = message != null && !message.isEmpty();

		if (hasTitle) {
			cursorY += 5.0F;
			nvg.drawText(title, x + padding, cursorY, Color.WHITE, 9.6F, Fonts.MEDIUM);
			cursorY += 11.0F;
		}

		if (hasMessage) {
			cursorY += (hasTitle ? 2.0F : 5.0F);
			nvg.drawTextBox(message, x + padding, cursorY, imageWidth, Color.WHITE, 7.6F, Fonts.REGULAR);
			cursorY += Math.max(9.0F, nvg.getTextBoxHeight(message, 7.6F, Fonts.REGULAR, imageWidth));
		}

		if (expand > 0.02F && !buttons.isEmpty()) {
			nvg.save();
			nvg.scissor(x, y, width, height);
			float btnY = cursorY + 4.0F - ((1.0F - expand) * 4.0F);
			drawButtons(nvg, x + padding, btnY, imageWidth, buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY);
			nvg.restore();
		}

		nvg.restore();
	}

	private void drawStandardNotification(NanoVGManager nvg, ScaledResolution sr, AccentColor currentColor, float offsetY, float expand, int mouseX, int mouseY) {
		float outerRadius = 6.0F;
		float buttonPadding = 4.0F;
		float innerRadius = outerRadius - buttonPadding;
		float titleWidth = nvg.getTextWidth(title, 9.6F, Fonts.MEDIUM);
		float messageWidth = nvg.getTextWidth(message, 7.6F, Fonts.REGULAR);
		float baseWidth = Math.max(titleWidth, messageWidth) + 31.0F;

		float buttonHeight = 16.0F;
		float maxWidth = baseWidth;
		if (!buttons.isEmpty() && expand > 0.01F) {
			float minButtonWidth = buttons.size() * 52.0F + 12.0F;
			if (minButtonWidth > baseWidth) {
				maxWidth = baseWidth + (minButtonWidth - baseWidth) * expand;
			}
		}

		float height = 29.0F + expand * (buttonHeight + 6.0F);

		float x = sr.getScaledWidth() - maxWidth - 8.0F;
		float y = sr.getScaledHeight() - height - 8.0F - offsetY;
		float slideOffset = Math.max(160.0F, maxWidth + 16.0F) * (1.0F - animation.getValueFloat());

		this.cardX = x + slideOffset;
		this.cardY = y;
		this.cardWidth = maxWidth;
		this.cardHeight = height;

		nvg.save();
		nvg.translate(slideOffset, 0);

		nvg.drawShadow(x, y, maxWidth, height, outerRadius);
		nvg.drawGradientRoundedRect(
				x, y, maxWidth, height, outerRadius,
				ColorUtils.applyAlpha(currentColor.getColor1(), 220),
				ColorUtils.applyAlpha(currentColor.getColor2(), 220)
		);
		nvg.drawText(type.getIcon(), x + 5, y + 6F, Color.WHITE, 17, Fonts.LEGACYICON);
		nvg.drawText(title, x + 26, y + 6F, Color.WHITE, 9.6F, Fonts.MEDIUM);
		nvg.drawText(message, x + 26, y + 17.5F, Color.WHITE, 7.5F, Fonts.REGULAR);

		if (expand > 0.02F && !buttons.isEmpty()) {
			nvg.save();
			nvg.scissor(x, y, maxWidth, height);
			float btnY = y + 30.0F - ((1.0F - expand) * 4.0F);
			drawButtons(nvg, x + buttonPadding, btnY, maxWidth - (buttonPadding * 2.0F), buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY);
			nvg.restore();
		}

		nvg.restore();
	}

	private void drawButtons(NanoVGManager nvg, float startX, float startY, float totalWidth, float height, float radius, float slideOffset, float expand, int mouseX, int mouseY) {
		int count = buttons.size();
		if (count == 0) {
			return;
		}

		float clampedExpand = Math.max(0.0F, Math.min(1.0F, expand));
		float gap = 4.0F;
		float btnWidth = (totalWidth - (gap * (count - 1))) / count;

		for (int i = 0; i < count; i++) {
			NotificationButton button = buttons.get(i);
			float bx = startX + i * (btnWidth + gap);
			button.setBounds(bx + slideOffset, startY, btnWidth, height);

			boolean hovered = buttonsVisible && button.isHovered(mouseX, mouseY);
			int bgAlpha = (int) ((hovered ? 75 : 40) * clampedExpand);
			int textAlpha = (int) (255 * clampedExpand);
			Color bg = new Color(255, 255, 255, bgAlpha);
			Color textColor = new Color(255, 255, 255, textAlpha);

			nvg.drawRoundedRect(bx, startY, btnWidth, height, radius, bg);
			nvg.drawCenteredText(
					button.getLabel(),
					bx + (btnWidth / 2.0F),
					startY + (height / 2.0F),
					textColor,
					7.5F,
					Fonts.MEDIUM
			);
		}
	}

	public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (mouseButton != 0 || !buttonsVisible || buttonExpandAnimation.getValue() < 0.5F || animation == null || !isShown()) {
			return false;
		}

		for (NotificationButton button : buttons) {
			if (button.isHovered(mouseX, mouseY)) {
				if (button.getAction() != null) {
					button.getAction().run();
				}
				if (button.isDismissOnClick()) {
					dismiss();
				}
				return true;
			}
		}

		return false;
	}

	public void dismiss() {
		if (animation != null) {
			animation.setDirection(Direction.BACKWARDS);
		}
	}

	public void show() {
		animation = new EaseBackIn(300, 1, 0);
		animation.setDirection(Direction.FORWARDS);
		animation.reset();
		buttonExpandAnimation.setValue(shouldShowButtons() ? 1.0F : 0.0F);
		timer.reset();
	}

	public boolean isShown() {
		return animation != null && !animation.isDone(Direction.BACKWARDS);
	}

	public boolean isDismissing() {
		return animation != null && animation.getDirection() == Direction.BACKWARDS;
	}

	public Animation getAnimation() {
		return animation;
	}

	public TimerUtils getTimer() {
		return timer;
	}

	public File getThumbnail() {
		return thumbnail;
	}
}
