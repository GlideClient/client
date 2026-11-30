package com.glideclient.util;

import com.glideclient.types.Rect;

public class DragElement {
    private int draggingX, draggingY;
    private Rect bounds = new Rect();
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
}
