package com.glideclient.util;

import com.glideclient.types.Rect;

public class DragElement {
    private float dragOffsetX, dragOffsetY;
    private final Rect bounds = new Rect();
    private boolean dragging, locked;

    public boolean locked() {
        return locked;
    }

    public Rect bounds() {
        return bounds;
    }

    public DragElement setLocked(boolean locked) {
        this.locked = locked;
        return this;
    }

    public boolean isDragging() {
        return dragging;
    }

    public boolean beginDrag(float mouseX, float mouseY) {
        if (locked || !bounds.contains(mouseX, mouseY)) {
            return false;
        }

        dragging = true;
        dragOffsetX = bounds.x - mouseX;
        dragOffsetY = bounds.y - mouseY;
        return true;
    }

    public void dragTo(float mouseX, float mouseY) {
        if (dragging) {
            bounds.setPosition(mouseX + dragOffsetX, mouseY + dragOffsetY);
        }
    }

    public void endDrag() {
        dragging = false;
    }
}
