package me.eldodebug.soar.management.notification;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import javax.imageio.ImageIO;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.gui.GuiGameMenu;
import me.eldodebug.soar.management.file.FileManager;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.utils.MacOSUtils;
import me.eldodebug.soar.utils.transferable.FileTransferable;
import me.eldodebug.soar.utils.transferable.ImageTransferable;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;

public class NotificationManager {

	private static final long SCREENSHOT_RECALL_WINDOW_MS = 60_000L;

	private final LinkedBlockingQueue<Notification> notifications = new LinkedBlockingQueue<Notification>();
	private final NotificationHandler handler;

	private volatile File lastScreenshotFile;
	private volatile long lastScreenshotTime;
	private volatile boolean screenshotMoveNoticeShown;

	public NotificationManager() {
		this.handler = new NotificationHandler(notifications);
		Glide.getInstance().getEventManager().register(handler);
		this.screenshotMoveNoticeShown = getScreenshotNoticeFlagFile().exists();
	}

	public void post(TranslateText title, TranslateText message, NotificationType type) {
		notifications.add(new Notification(title, message, type));
	}

	public void post(String title, String message, NotificationType type) {
		notifications.add(new Notification(title, message, type));
	}

	public void post(String title, String message, NotificationType type, List<NotificationButton> buttons) {
		notifications.add(new Notification(title, message, type, buttons));
	}

	public void post(String title, String message, ResourceLocation iconImage) {
		notifications.add(new Notification(title, message, iconImage));
	}

	public void postScreenshot(File screenshotFile) {
		if (screenshotFile == null) {
			return;
		}
		this.lastScreenshotFile = screenshotFile;
		this.lastScreenshotTime = System.currentTimeMillis();
		enqueueScreenshotNotification(screenshotFile);

		if (!screenshotMoveNoticeShown) {
			screenshotMoveNoticeShown = true;
			markScreenshotNoticeShown();
			post("Screenshots have moved", "Open chat to access the tools you expect", NotificationType.INFO);
		}
	}

	private File getScreenshotNoticeFlagFile() {
		FileManager fileManager = Glide.getInstance().getFileManager();
		File screenshotCacheDir = new File(fileManager.getCacheDir(), "screenshot");
		return new File(screenshotCacheDir, "notice_shown");
	}

	private void markScreenshotNoticeShown() {
		try {
			File flag = getScreenshotNoticeFlagFile();
			if (flag.getParentFile() != null && !flag.getParentFile().exists()) {
				flag.getParentFile().mkdirs();
			}
			flag.createNewFile();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void enqueueScreenshotNotification(File screenshotFile) {
		NotificationButton[] copyBtnHolder = new NotificationButton[1];
		copyBtnHolder[0] = new NotificationButton("Copy", () -> {
			copyScreenshotToClipboard(screenshotFile);
			copyBtnHolder[0].setLabel("Copied!");
		}, false);

		NotificationButton openBtn = new NotificationButton("Open", () -> {
			Glide.getInstance().getModMenu().openScreenshot(screenshotFile);
		}, true);

		notifications.add(new Notification(
				"",
				"",
				NotificationType.INFO,
				screenshotFile,
				Arrays.asList(copyBtnHolder[0], openBtn)
		));
	}

	public static void copyScreenshotToClipboard(File file) {
		if (file == null || !file.exists()) {
			return;
		}
		Thread thread = new Thread(() -> {
			try {
				if (Util.getOSType() == Util.EnumOS.OSX) {
					MacOSUtils.copyPngToClipboard(file);
				} else {
					BufferedImage image = ImageIO.read(file);
					if (image != null) {
						Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransferable(image), null);
					} else {
						Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new FileTransferable(file), null);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}, "Glide-Clipboard-Copy");
		thread.setDaemon(true);
		thread.start();
	}

	public void onGuiOpen(GuiScreen screen) {
		if (!isClickableGui(screen)) {
			return;
		}

		File file = this.lastScreenshotFile;
		if (file == null || !file.exists()) {
			return;
		}

		if (System.currentTimeMillis() - this.lastScreenshotTime > SCREENSHOT_RECALL_WINDOW_MS) {
			return;
		}

		if (handler.hasThumbnail(file)) {
			return;
		}

		for (Notification queued : notifications) {
			if (file.equals(queued.getThumbnail())) {
				return;
			}
		}

		enqueueScreenshotNotification(file);
	}

	public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
		return handler.mouseClicked(mouseX, mouseY, mouseButton);
	}

	public static boolean isClickableGui(GuiScreen screen) {
		return screen instanceof GuiChat
				|| screen instanceof GuiContainer
				|| screen instanceof GuiGameMenu;
	}
}
