package com.glideclient.lwjgl.input;

import com.glideclient.lwjgl.opengl.Display;
import org.lwjgl.sdl.SDL_Event;

import java.util.ArrayDeque;
import java.util.Queue;

import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLMouse.*;
import static org.lwjgl.sdl.SDLVideo.*;

public final class Mouse {

    private static final int MAX_BUTTONS = 8;
    private static final boolean[] buttonStates = new boolean[MAX_BUTTONS];
    private static final Queue<MouseEvent> eventQueue = new ArrayDeque<>();

    private static int x, y;
    private static boolean insideWindow;
    private static boolean grabbed;

    private static float motionDX = 0, motionDY = 0;

    private static boolean anyButtonDown = false;

    private Mouse() {
    }

    public static void handle(SDL_Event event) {
        switch (event.type()) {
            case SDL_EVENT_MOUSE_MOTION:
                x = (int) event.motion().x();
                y = (int) event.motion().y();
                insideWindow = true;

                motionDX += event.motion().xrel();
                motionDY += event.motion().yrel();

                if (anyButtonDown) {
                    MouseEvent motion = new MouseEvent();
                    motion.x = x;
                    motion.y = y;
                    motion.dx = 0;
                    motion.dy = 0;
                    motion.button = -1;
                    motion.state = false;
                    motion.wheelY = 0;
                    motion.wheelX = 0;
                    eventQueue.add(motion);
                }
                break;

            case SDL_EVENT_MOUSE_BUTTON_DOWN:
            case SDL_EVENT_MOUSE_BUTTON_UP:
                int btn = mapButton(event.button().button());
                boolean pressed = event.type() == SDL_EVENT_MOUSE_BUTTON_DOWN;

                if (btn >= 0 && btn < MAX_BUTTONS) {
                    buttonStates[btn] = pressed;
                }

                anyButtonDown = false;
                for (boolean state : buttonStates) {
                    if (state) {
                        anyButtonDown = true;
                        break;
                    }
                }

                MouseEvent buttonEvent = new MouseEvent();
                buttonEvent.button = btn;
                buttonEvent.state = pressed;
                buttonEvent.x = x;
                buttonEvent.y = y;
                buttonEvent.dx = 0;
                buttonEvent.dy = 0;
                buttonEvent.wheelY = 0;
                buttonEvent.wheelX = 0;
                eventQueue.add(buttonEvent);
                break;

            case SDL_EVENT_MOUSE_WHEEL:
                MouseEvent wheelEvent = new MouseEvent();
                wheelEvent.button = -1;
                wheelEvent.state = false;
                wheelEvent.wheelY = (int) (event.wheel().y() * 120); // LWJGL2 standard
                wheelEvent.wheelX = (int) (event.wheel().x() * 120);
                wheelEvent.x = x;
                wheelEvent.y = y;
                wheelEvent.dx = 0;
                wheelEvent.dy = 0;
                eventQueue.add(wheelEvent);
                break;

            case SDL_EVENT_WINDOW_MOUSE_LEAVE:
                insideWindow = false;
                break;

            case SDL_EVENT_WINDOW_MOUSE_ENTER:
                insideWindow = true;
                break;
        }
    }

    private static int currentButton = -1;
    private static boolean currentState = false;
    private static int currentWheelY = 0;
    private static int currentWheelX = 0;
    private static float currentX = 0, currentY = 0;

    public static boolean next() {
        MouseEvent e = eventQueue.poll();
        if (e != null) {
            currentButton = e.button;
            currentState = e.state;
            currentWheelY = e.wheelY;
            currentWheelX = e.wheelX;
            currentX = e.x;
            currentY = e.y;
            return true;
        }

        return false;
    }

    public static int getEventButton() {
        return currentButton;
    }

    public static boolean getEventButtonState() {
        return currentState;
    }

    public static int getEventDWheelY() {
        return currentWheelY;
    }

    public static int getEventDWheelX() {
        return currentWheelX;
    }

    public static int getDWheelY() {
        return currentWheelY;
    }

    public static int getDWheelX() {
        return currentWheelX;
    }

    public static int getDWheel() {
        return currentWheelY;
    }

    public static int getEventDWheel() {
        return currentWheelY;
    }

    public static int getX() {
        return (int) x;
    }

    public static int getY() {
        return (int) (Display.getHeight() - y);
    } // invert Y for Minecraft

    public static int getEventX() {
        return (int) currentX;
    }

    public static int getEventY() {
        return (int) (Display.getHeight() - currentY);
    }

    public static int getDX() {
        int dx = (int) motionDX;
        motionDX -= dx;
        return dx;
    }

    public static int getDY() {
        int dy = (int) -motionDY;
        motionDY += dy;
        return dy;
    }

    public static boolean isButtonDown(int button) {
        return button >= 0 && button < MAX_BUTTONS && buttonStates[button];
    }

    public static boolean isInsideWindow() {
        return insideWindow;
    }

    public static void setGrabbed(boolean grab) {
        grabbed = grab;
        if (!Display.isCreated()) return;
        long window = Display.getWindow();
        SDL_SetWindowMouseGrab(window, grab);
        SDL_SetWindowRelativeMouseMode(window, grab);
        motionDX = 0;
        motionDY = 0;
    }

    public static void onFocusChanged(boolean focused) {
        if (!Display.isCreated()) return;
        long window = Display.getWindow();
        if (focused && grabbed) {
            SDL_SetWindowMouseGrab(window, true);
            SDL_SetWindowRelativeMouseMode(window, true);
            motionDX = 0;
            motionDY = 0;
        } else if (!focused) {
            SDL_SetWindowMouseGrab(window, false);
            SDL_SetWindowRelativeMouseMode(window, false);
            for (int i = 0; i < buttonStates.length; i++) {
                buttonStates[i] = false;
            }
            anyButtonDown = false;
            motionDX = 0;
            motionDY = 0;
        }
    }

    public static boolean isGrabbed() {
        return grabbed;
    }

    public static void setCursorPosition(int newX, int newY) {
        if (!Display.isCreated()) return;
        int sdlY = Display.getHeight() - newY;
        SDL_WarpMouseInWindow(Display.getWindow(), newX, sdlY);
        x = newX;
        y = sdlY;
    }

    public static boolean isCreated() {
        return Display.isCreated();
    }

    private static int mapButton(int sdlButton) {
        switch (sdlButton) {
            case SDL_BUTTON_LEFT:
                return 0;
            case SDL_BUTTON_RIGHT:
                return 1;
            case SDL_BUTTON_MIDDLE:
                return 2;
            case SDL_BUTTON_X1:
                return 3;
            case SDL_BUTTON_X2:
                return 4;
            default:
                return -1;
        }
    }

    private static class MouseEvent {
        int button;
        boolean state;
        int wheelY, wheelX;
        int x, y;
        float dx, dy;
    }
}
