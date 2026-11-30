package me.eldodebug.soar.management.notification;

import java.io.File;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRenderNotification;
import me.eldodebug.soar.management.mods.impl.asyncscreenshot.AsyncScreenshots;
import me.eldodebug.soar.utils.buffer.ScreenAlpha;

public class NotificationHandler {

	private static final int MAX_VISIBLE_NOTIFICATIONS = 5;
	private static final float STACK_SPACING = 6.0F;

	private final LinkedBlockingQueue<Notification> notifications;
	private final CopyOnWriteArrayList<Notification> activeNotifications = new CopyOnWriteArrayList<Notification>();
	private final ScreenAlpha sharedScreenAlpha = new ScreenAlpha();

	public NotificationHandler(LinkedBlockingQueue<Notification> notifications) {
		this.notifications = notifications;
	}

	@EventTarget
	public void onRenderNotification(EventRenderNotification event) {
		if (AsyncScreenshots.isPendingCapture()) {
			return;
		}

		Notification next;
		while ((next = notifications.poll()) != null) {
			next.show();
			activeNotifications.add(next);
		}

		activeNotifications.removeIf(n -> !n.isShown());

		// If too many stack at once (e.g. screenshot spam), smoothly dismiss the oldest ones
		int visibleCount = 0;
		for (int i = activeNotifications.size() - 1; i >= 0; i--) {
			Notification n = activeNotifications.get(i);
			if (!n.isDismissing()) {
				visibleCount++;
				if (visibleCount > MAX_VISIBLE_NOTIFICATIONS) {
					n.dismiss();
				}
			}
		}

		float offsetY = 0.0F;
		for (Notification n : activeNotifications) {
			n.draw(sharedScreenAlpha, offsetY);
			offsetY += n.getHeight() + STACK_SPACING;
		}
	}

	public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
		for (Notification n : activeNotifications) {
			if (n.isShown() && n.mouseClicked(mouseX, mouseY, mouseButton)) {
				return true;
			}
		}
		return false;
	}

	public boolean hasThumbnail(File file) {
		if (file == null) {
			return false;
		}
		for (Notification n : activeNotifications) {
			if (n.isShown() && !n.isDismissing() && file.equals(n.getThumbnail())) {
				return true;
			}
		}
		return false;
	}
}
