package me.eldodebug.soar.management.notification;

public class NotificationButton {

	private String label;
	private final Runnable action;
	private final boolean dismissOnClick;

	private float x, y, width, height;

	public NotificationButton(String label, Runnable action) {
		this(label, action, true);
	}

	public NotificationButton(String label, Runnable action, boolean dismissOnClick) {
		this.label = label;
		this.action = action;
		this.dismissOnClick = dismissOnClick;
	}

	public void setBounds(float x, float y, float width, float height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}

	public boolean isHovered(int mouseX, int mouseY) {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public Runnable getAction() {
		return action;
	}

	public boolean isDismissOnClick() {
		return dismissOnClick;
	}
}
