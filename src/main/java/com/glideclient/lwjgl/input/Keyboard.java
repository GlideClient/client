package com.glideclient.lwjgl.input;

import com.glideclient.lwjgl.opengl.Display;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDL_Event;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLScancode.*;

public final class Keyboard {

    private static final Queue<KeyEvent> eventQueue = new ArrayDeque<>();
    private static final boolean[] keyStates = new boolean[256];

    private static KeyEvent currentEvent;

    private Keyboard() {
    }

    public static void handle(SDL_Event event) {
        switch (event.type()) {

            case SDL_EVENT_KEY_DOWN:
            case SDL_EVENT_KEY_UP: {
                boolean pressed = event.type() == SDL_EVENT_KEY_DOWN;

                if (pressed && event.key().repeat() && !repeatEventsEnabled) {
                    break;
                }

                int lwjglKey = mapKey(event.key().scancode());

                if (lwjglKey >= 0 && lwjglKey < keyStates.length) {
                    keyStates[lwjglKey] = pressed;
                }

                KeyEvent e = new KeyEvent();
                e.key = lwjglKey;
                e.state = pressed;
                e.character = '\0';
                if (event.key().repeat()) {
                    e.repeat = true;
                }

                eventQueue.add(e);
                break;
            }

            case SDL_EVENT_TEXT_INPUT: {
                String text = event.text().textString();

                for (int i = 0; i < text.length(); i++) {
                    KeyEvent e = new KeyEvent();
                    e.key = 0;
                    e.state = true;
                    e.character = text.charAt(i);
                    eventQueue.add(e);
                }
                break;
            }
        }
    }

    private static int currentKey;
    private static boolean currentState;
    private static char currentCharacter;
    private static boolean repeatEvent;
    private static boolean repeatEventsEnabled;

    public static boolean next() {
        KeyEvent e = eventQueue.poll();
        if (e != null) {
            currentKey = e.key;
            currentState = e.state;
            currentCharacter = e.character;
            repeatEvent = e.repeat;
            return true;
        }
        return false;
    }

    public static int getEventKey() {
        return currentKey;
    }

    public static boolean getEventKeyState() {
        return currentState;
    }

    public static char getEventCharacter() {
        return currentCharacter;
    }

    public static boolean isKeyDown(int key) {
        return key >= 0 && key < keyStates.length && keyStates[key];
    }

    public static boolean isRepeatEvent() {
        return repeatEvent;
    }

    private static int mapKey(int scancode) {
        switch (scancode) {
            case SDL_SCANCODE_ESCAPE: return KEY_ESCAPE;
            case SDL_SCANCODE_1: return KEY_1;
            case SDL_SCANCODE_2: return KEY_2;
            case SDL_SCANCODE_3: return KEY_3;
            case SDL_SCANCODE_4: return KEY_4;
            case SDL_SCANCODE_5: return KEY_5;
            case SDL_SCANCODE_6: return KEY_6;
            case SDL_SCANCODE_7: return KEY_7;
            case SDL_SCANCODE_8: return KEY_8;
            case SDL_SCANCODE_9: return KEY_9;
            case SDL_SCANCODE_0: return KEY_0;
            case SDL_SCANCODE_MINUS: return KEY_MINUS;
            case SDL_SCANCODE_EQUALS: return KEY_EQUALS;
            case SDL_SCANCODE_BACKSPACE: return KEY_BACK;
            case SDL_SCANCODE_TAB: return KEY_TAB;
            case SDL_SCANCODE_Q: return KEY_Q;
            case SDL_SCANCODE_W: return KEY_W;
            case SDL_SCANCODE_E: return KEY_E;
            case SDL_SCANCODE_R: return KEY_R;
            case SDL_SCANCODE_T: return KEY_T;
            case SDL_SCANCODE_Y: return KEY_Y;
            case SDL_SCANCODE_U: return KEY_U;
            case SDL_SCANCODE_I: return KEY_I;
            case SDL_SCANCODE_O: return KEY_O;
            case SDL_SCANCODE_P: return KEY_P;
            case SDL_SCANCODE_LEFTBRACKET: return KEY_LBRACKET;
            case SDL_SCANCODE_RIGHTBRACKET: return KEY_RBRACKET;
            case SDL_SCANCODE_RETURN: return KEY_RETURN;
            case SDL_SCANCODE_LCTRL: return KEY_LCONTROL;
            case SDL_SCANCODE_A: return KEY_A;
            case SDL_SCANCODE_S: return KEY_S;
            case SDL_SCANCODE_D: return KEY_D;
            case SDL_SCANCODE_F: return KEY_F;
            case SDL_SCANCODE_G: return KEY_G;
            case SDL_SCANCODE_H: return KEY_H;
            case SDL_SCANCODE_J: return KEY_J;
            case SDL_SCANCODE_K: return KEY_K;
            case SDL_SCANCODE_L: return KEY_L;
            case SDL_SCANCODE_SEMICOLON: return KEY_SEMICOLON;
            case SDL_SCANCODE_APOSTROPHE: return KEY_APOSTROPHE;
            case SDL_SCANCODE_GRAVE: return KEY_GRAVE;
            case SDL_SCANCODE_LSHIFT: return KEY_LSHIFT;
            case SDL_SCANCODE_BACKSLASH: return KEY_BACKSLASH;
            case SDL_SCANCODE_Z: return KEY_Z;
            case SDL_SCANCODE_X: return KEY_X;
            case SDL_SCANCODE_C: return KEY_C;
            case SDL_SCANCODE_V: return KEY_V;
            case SDL_SCANCODE_B: return KEY_B;
            case SDL_SCANCODE_N: return KEY_N;
            case SDL_SCANCODE_M: return KEY_M;
            case SDL_SCANCODE_COMMA: return KEY_COMMA;
            case SDL_SCANCODE_PERIOD: return KEY_PERIOD;
            case SDL_SCANCODE_SLASH: return KEY_SLASH;
            case SDL_SCANCODE_RSHIFT: return KEY_RSHIFT;
            case SDL_SCANCODE_KP_MULTIPLY: return KEY_MULTIPLY;
            case SDL_SCANCODE_LALT: return KEY_LMENU;
            case SDL_SCANCODE_SPACE: return KEY_SPACE;
            case SDL_SCANCODE_CAPSLOCK: return KEY_CAPITAL;
            case SDL_SCANCODE_F1: return KEY_F1;
            case SDL_SCANCODE_F2: return KEY_F2;
            case SDL_SCANCODE_F3: return KEY_F3;
            case SDL_SCANCODE_F4: return KEY_F4;
            case SDL_SCANCODE_F5: return KEY_F5;
            case SDL_SCANCODE_F6: return KEY_F6;
            case SDL_SCANCODE_F7: return KEY_F7;
            case SDL_SCANCODE_F8: return KEY_F8;
            case SDL_SCANCODE_F9: return KEY_F9;
            case SDL_SCANCODE_F10: return KEY_F10;
            case SDL_SCANCODE_NUMLOCKCLEAR: return KEY_NUMLOCK;
            case SDL_SCANCODE_SCROLLLOCK: return KEY_SCROLL;
            case SDL_SCANCODE_KP_7: return KEY_NUMPAD7;
            case SDL_SCANCODE_KP_8: return KEY_NUMPAD8;
            case SDL_SCANCODE_KP_9: return KEY_NUMPAD9;
            case SDL_SCANCODE_KP_MINUS: return KEY_SUBTRACT;
            case SDL_SCANCODE_KP_4: return KEY_NUMPAD4;
            case SDL_SCANCODE_KP_5: return KEY_NUMPAD5;
            case SDL_SCANCODE_KP_6: return KEY_NUMPAD6;
            case SDL_SCANCODE_KP_PLUS: return KEY_ADD;
            case SDL_SCANCODE_KP_1: return KEY_NUMPAD1;
            case SDL_SCANCODE_KP_2: return KEY_NUMPAD2;
            case SDL_SCANCODE_KP_3: return KEY_NUMPAD3;
            case SDL_SCANCODE_KP_0: return KEY_NUMPAD0;
            case SDL_SCANCODE_KP_PERIOD: return KEY_DECIMAL;
            case SDL_SCANCODE_F11: return KEY_F11;
            case SDL_SCANCODE_F12: return KEY_F12;
            case SDL_SCANCODE_F13: return KEY_F13;
            case SDL_SCANCODE_F14: return KEY_F14;
            case SDL_SCANCODE_F15: return KEY_F15;
            case SDL_SCANCODE_F16: return KEY_F16;
            case SDL_SCANCODE_F17: return KEY_F17;
            case SDL_SCANCODE_F18: return KEY_F18;
            case SDL_SCANCODE_F19: return KEY_F19;
            case SDL_SCANCODE_PAUSE: return KEY_PAUSE;
            case SDL_SCANCODE_INSERT: return KEY_INSERT;
            case SDL_SCANCODE_HOME: return KEY_HOME;
            case SDL_SCANCODE_PAGEUP: return KEY_PRIOR;
            case SDL_SCANCODE_DELETE: return KEY_DELETE;
            case SDL_SCANCODE_END: return KEY_END;
            case SDL_SCANCODE_PAGEDOWN: return KEY_NEXT;
            case SDL_SCANCODE_RIGHT: return KEY_RIGHT;
            case SDL_SCANCODE_LEFT: return KEY_LEFT;
            case SDL_SCANCODE_DOWN: return KEY_DOWN;
            case SDL_SCANCODE_UP: return KEY_UP;
            case SDL_SCANCODE_KP_DIVIDE: return KEY_DIVIDE;
            case SDL_SCANCODE_KP_ENTER: return KEY_NUMPADENTER;
            case SDL_SCANCODE_RCTRL: return KEY_RCONTROL;
            case SDL_SCANCODE_KP_COMMA: return KEY_NUMPADCOMMA;
            case SDL_SCANCODE_RALT: return KEY_RMENU;
            case SDL_SCANCODE_SYSREQ: return KEY_SYSRQ;
            case SDL_SCANCODE_APPLICATION: return KEY_APPS;
            case SDL_SCANCODE_POWER: return KEY_POWER;
            case SDL_SCANCODE_CLEAR: return KEY_CLEAR;
            case SDL_SCANCODE_LGUI: return KEY_LMETA;
            case SDL_SCANCODE_RGUI: return KEY_RMETA;
            case SDL_SCANCODE_SLEEP: return KEY_SLEEP;
            default: return KEY_NONE;
        }
    }


    public static final int CHAR_NONE = '\0';
    public static final int KEY_NONE = 0x00;
    public static final int KEY_ESCAPE = 0x01;
    public static final int KEY_1 = 0x02;
    public static final int KEY_2 = 0x03;
    public static final int KEY_3 = 0x04;
    public static final int KEY_4 = 0x05;
    public static final int KEY_5 = 0x06;
    public static final int KEY_6 = 0x07;
    public static final int KEY_7 = 0x08;
    public static final int KEY_8 = 0x09;
    public static final int KEY_9 = 0x0A;
    public static final int KEY_0 = 0x0B;
    public static final int KEY_MINUS = 0x0C; /* - on main keyboard */
    public static final int KEY_EQUALS = 0x0D;
    public static final int KEY_BACK = 0x0E; /* backspace */
    public static final int KEY_TAB = 0x0F;
    public static final int KEY_Q = 0x10;
    public static final int KEY_W = 0x11;
    public static final int KEY_E = 0x12;
    public static final int KEY_R = 0x13;
    public static final int KEY_T = 0x14;
    public static final int KEY_Y = 0x15;
    public static final int KEY_U = 0x16;
    public static final int KEY_I = 0x17;
    public static final int KEY_O = 0x18;
    public static final int KEY_P = 0x19;
    public static final int KEY_LBRACKET = 0x1A;
    public static final int KEY_RBRACKET = 0x1B;
    public static final int KEY_RETURN = 0x1C; /* Enter on main keyboard */
    public static final int KEY_LCONTROL = 0x1D;
    public static final int KEY_A = 0x1E;
    public static final int KEY_S = 0x1F;
    public static final int KEY_D = 0x20;
    public static final int KEY_F = 0x21;
    public static final int KEY_G = 0x22;
    public static final int KEY_H = 0x23;
    public static final int KEY_J = 0x24;
    public static final int KEY_K = 0x25;
    public static final int KEY_L = 0x26;
    public static final int KEY_SEMICOLON = 0x27;
    public static final int KEY_APOSTROPHE = 0x28;
    public static final int KEY_GRAVE = 0x29; /* accent grave */
    public static final int KEY_LSHIFT = 0x2A;
    public static final int KEY_BACKSLASH = 0x2B;
    public static final int KEY_Z = 0x2C;
    public static final int KEY_X = 0x2D;
    public static final int KEY_C = 0x2E;
    public static final int KEY_V = 0x2F;
    public static final int KEY_B = 0x30;
    public static final int KEY_N = 0x31;
    public static final int KEY_M = 0x32;
    public static final int KEY_COMMA = 0x33;
    public static final int KEY_PERIOD = 0x34; /* . on main keyboard */
    public static final int KEY_SLASH = 0x35; /* / on main keyboard */
    public static final int KEY_RSHIFT = 0x36;
    public static final int KEY_MULTIPLY = 0x37; /* * on numeric keypad */
    public static final int KEY_LMENU = 0x38; /* left Alt */
    public static final int KEY_SPACE = 0x39;
    public static final int KEY_CAPITAL = 0x3A;
    public static final int KEY_F1 = 0x3B;
    public static final int KEY_F2 = 0x3C;
    public static final int KEY_F3 = 0x3D;
    public static final int KEY_F4 = 0x3E;
    public static final int KEY_F5 = 0x3F;
    public static final int KEY_F6 = 0x40;
    public static final int KEY_F7 = 0x41;
    public static final int KEY_F8 = 0x42;
    public static final int KEY_F9 = 0x43;
    public static final int KEY_F10 = 0x44;
    public static final int KEY_NUMLOCK = 0x45;
    public static final int KEY_SCROLL = 0x46; /* Scroll Lock */
    public static final int KEY_NUMPAD7 = 0x47;
    public static final int KEY_NUMPAD8 = 0x48;
    public static final int KEY_NUMPAD9 = 0x49;
    public static final int KEY_SUBTRACT = 0x4A; /* - on numeric keypad */
    public static final int KEY_NUMPAD4 = 0x4B;
    public static final int KEY_NUMPAD5 = 0x4C;
    public static final int KEY_NUMPAD6 = 0x4D;
    public static final int KEY_ADD = 0x4E; /* + on numeric keypad */
    public static final int KEY_NUMPAD1 = 0x4F;
    public static final int KEY_NUMPAD2 = 0x50;
    public static final int KEY_NUMPAD3 = 0x51;
    public static final int KEY_NUMPAD0 = 0x52;
    public static final int KEY_DECIMAL = 0x53; /* . on numeric keypad */
    public static final int KEY_F11 = 0x57;
    public static final int KEY_F12 = 0x58;
    public static final int KEY_F13 = 0x64; /*                     (NEC PC98) */
    public static final int KEY_F14 = 0x65; /*                     (NEC PC98) */
    public static final int KEY_F15 = 0x66; /*                     (NEC PC98) */
    public static final int KEY_F16 = 0x67; /* Extended Function keys - (Mac) */
    public static final int KEY_F17 = 0x68;
    public static final int KEY_F18 = 0x69;
    public static final int KEY_KANA = 0x70; /* (Japanese keyboard)            */
    public static final int KEY_F19 = 0x71; /* Extended Function keys - (Mac) */
    public static final int KEY_CONVERT = 0x79; /* (Japanese keyboard)            */
    public static final int KEY_NOCONVERT = 0x7B; /* (Japanese keyboard)            */
    public static final int KEY_YEN = 0x7D; /* (Japanese keyboard)            */
    public static final int KEY_NUMPADEQUALS = 0x8D; /* = on numeric keypad (NEC PC98) */
    public static final int KEY_CIRCUMFLEX = 0x90; /* (Japanese keyboard)            */
    public static final int KEY_AT = 0x91; /*                     (NEC PC98) */
    public static final int KEY_COLON = 0x92; /*                     (NEC PC98) */
    public static final int KEY_UNDERLINE = 0x93; /*                     (NEC PC98) */
    public static final int KEY_KANJI = 0x94; /* (Japanese keyboard)            */
    public static final int KEY_STOP = 0x95; /*                     (NEC PC98) */
    public static final int KEY_AX = 0x96; /*                     (Japan AX) */
    public static final int KEY_UNLABELED = 0x97; /*                        (J3100) */
    public static final int KEY_NUMPADENTER = 0x9C; /* Enter on numeric keypad */
    public static final int KEY_RCONTROL = 0x9D;
    public static final int KEY_SECTION = 0xA7; /* Section symbol (Mac) */
    public static final int KEY_NUMPADCOMMA = 0xB3; /* , on numeric keypad (NEC PC98) */
    public static final int KEY_DIVIDE = 0xB5; /* / on numeric keypad */
    public static final int KEY_SYSRQ = 0xB7;
    public static final int KEY_RMENU = 0xB8; /* right Alt */
    public static final int KEY_FUNCTION = 0xC4; /* Function (Mac) */
    public static final int KEY_PAUSE = 0xC5; /* Pause */
    public static final int KEY_HOME = 0xC7; /* Home on arrow keypad */
    public static final int KEY_UP = 0xC8; /* UpArrow on arrow keypad */
    public static final int KEY_PRIOR = 0xC9; /* PgUp on arrow keypad */
    public static final int KEY_LEFT = 0xCB; /* LeftArrow on arrow keypad */
    public static final int KEY_RIGHT = 0xCD; /* RightArrow on arrow keypad */
    public static final int KEY_END = 0xCF; /* End on arrow keypad */
    public static final int KEY_DOWN = 0xD0; /* DownArrow on arrow keypad */
    public static final int KEY_NEXT = 0xD1; /* PgDn on arrow keypad */
    public static final int KEY_INSERT = 0xD2; /* Insert on arrow keypad */
    public static final int KEY_DELETE = 0xD3; /* Delete on arrow keypad */
    public static final int KEY_CLEAR = 0xDA; /* Clear key (Mac) */
    public static final int KEY_LMETA = 0xDB; /* Left Windows/Option key */
    public static final int KEY_LWIN = KEY_LMETA; /* Left Windows key */
    public static final int KEY_RMETA = 0xDC; /* Right Windows/Option key */
    public static final int KEY_RWIN = KEY_RMETA; /* Right Windows key */
    public static final int KEY_APPS = 0xDD; /* AppMenu key */
    public static final int KEY_POWER = 0xDE;
    public static final int KEY_SLEEP = 0xDF;
    public static final int KEYBOARD_SIZE = 256;

    public static boolean isCreated() {
        return Display.isCreated();
    }

    public static String getKeyName(int key) {
        int scancode = reverseMapKey(key);
        if (scancode != -1) {
            return SDLKeyboard.SDL_GetScancodeName(scancode);
        }
        return "UNKNOWN";
    }

    private static int reverseMapKey(int lwjglKey) {
        switch (lwjglKey) {
            case KEY_ESCAPE: return SDL_SCANCODE_ESCAPE;
            case KEY_1: return SDL_SCANCODE_1;
            case KEY_2: return SDL_SCANCODE_2;
            case KEY_3: return SDL_SCANCODE_3;
            case KEY_4: return SDL_SCANCODE_4;
            case KEY_5: return SDL_SCANCODE_5;
            case KEY_6: return SDL_SCANCODE_6;
            case KEY_7: return SDL_SCANCODE_7;
            case KEY_8: return SDL_SCANCODE_8;
            case KEY_9: return SDL_SCANCODE_9;
            case KEY_0: return SDL_SCANCODE_0;
            case KEY_MINUS: return SDL_SCANCODE_MINUS;
            case KEY_EQUALS: return SDL_SCANCODE_EQUALS;
            case KEY_BACK: return SDL_SCANCODE_BACKSPACE;
            case KEY_TAB: return SDL_SCANCODE_TAB;
            case KEY_Q: return SDL_SCANCODE_Q;
            case KEY_W: return SDL_SCANCODE_W;
            case KEY_E: return SDL_SCANCODE_E;
            case KEY_R: return SDL_SCANCODE_R;
            case KEY_T: return SDL_SCANCODE_T;
            case KEY_Y: return SDL_SCANCODE_Y;
            case KEY_U: return SDL_SCANCODE_U;
            case KEY_I: return SDL_SCANCODE_I;
            case KEY_O: return SDL_SCANCODE_O;
            case KEY_P: return SDL_SCANCODE_P;
            case KEY_LBRACKET: return SDL_SCANCODE_LEFTBRACKET;
            case KEY_RBRACKET: return SDL_SCANCODE_RIGHTBRACKET;
            case KEY_RETURN: return SDL_SCANCODE_RETURN;
            case KEY_LCONTROL: return SDL_SCANCODE_LCTRL;
            case KEY_A: return SDL_SCANCODE_A;
            case KEY_S: return SDL_SCANCODE_S;
            case KEY_D: return SDL_SCANCODE_D;
            case KEY_F: return SDL_SCANCODE_F;
            case KEY_G: return SDL_SCANCODE_G;
            case KEY_H: return SDL_SCANCODE_H;
            case KEY_J: return SDL_SCANCODE_J;
            case KEY_K: return SDL_SCANCODE_K;
            case KEY_L: return SDL_SCANCODE_L;
            case KEY_SEMICOLON: return SDL_SCANCODE_SEMICOLON;
            case KEY_APOSTROPHE: return SDL_SCANCODE_APOSTROPHE;
            case KEY_GRAVE: return SDL_SCANCODE_GRAVE;
            case KEY_LSHIFT: return SDL_SCANCODE_LSHIFT;
            case KEY_BACKSLASH: return SDL_SCANCODE_BACKSLASH;
            case KEY_Z: return SDL_SCANCODE_Z;
            case KEY_X: return SDL_SCANCODE_X;
            case KEY_C: return SDL_SCANCODE_C;
            case KEY_V: return SDL_SCANCODE_V;
            case KEY_B: return SDL_SCANCODE_B;
            case KEY_N: return SDL_SCANCODE_N;
            case KEY_M: return SDL_SCANCODE_M;
            case KEY_COMMA: return SDL_SCANCODE_COMMA;
            case KEY_PERIOD: return SDL_SCANCODE_PERIOD;
            case KEY_SLASH: return SDL_SCANCODE_SLASH;
            case KEY_RSHIFT: return SDL_SCANCODE_RSHIFT;
            case KEY_MULTIPLY: return SDL_SCANCODE_KP_MULTIPLY;
            case KEY_LMENU: return SDL_SCANCODE_LALT;
            case KEY_SPACE: return SDL_SCANCODE_SPACE;
            case KEY_CAPITAL: return SDL_SCANCODE_CAPSLOCK;
            case KEY_F1: return SDL_SCANCODE_F1;
            case KEY_F2: return SDL_SCANCODE_F2;
            case KEY_F3: return SDL_SCANCODE_F3;
            case KEY_F4: return SDL_SCANCODE_F4;
            case KEY_F5: return SDL_SCANCODE_F5;
            case KEY_F6: return SDL_SCANCODE_F6;
            case KEY_F7: return SDL_SCANCODE_F7;
            case KEY_F8: return SDL_SCANCODE_F8;
            case KEY_F9: return SDL_SCANCODE_F9;
            case KEY_F10: return SDL_SCANCODE_F10;
            case KEY_NUMLOCK: return SDL_SCANCODE_NUMLOCKCLEAR;
            case KEY_SCROLL: return SDL_SCANCODE_SCROLLLOCK;
            case KEY_NUMPAD7: return SDL_SCANCODE_KP_7;
            case KEY_NUMPAD8: return SDL_SCANCODE_KP_8;
            case KEY_NUMPAD9: return SDL_SCANCODE_KP_9;
            case KEY_SUBTRACT: return SDL_SCANCODE_KP_MINUS;
            case KEY_NUMPAD4: return SDL_SCANCODE_KP_4;
            case KEY_NUMPAD5: return SDL_SCANCODE_KP_5;
            case KEY_NUMPAD6: return SDL_SCANCODE_KP_6;
            case KEY_ADD: return SDL_SCANCODE_KP_PLUS;
            case KEY_NUMPAD1: return SDL_SCANCODE_KP_1;
            case KEY_NUMPAD2: return SDL_SCANCODE_KP_2;
            case KEY_NUMPAD3: return SDL_SCANCODE_KP_3;
            case KEY_NUMPAD0: return SDL_SCANCODE_KP_0;
            case KEY_DECIMAL: return SDL_SCANCODE_KP_PERIOD;
            case KEY_F11: return SDL_SCANCODE_F11;
            case KEY_F12: return SDL_SCANCODE_F12;
            case KEY_F13: return SDL_SCANCODE_F13;
            case KEY_F14: return SDL_SCANCODE_F14;
            case KEY_F15: return SDL_SCANCODE_F15;
            case KEY_F16: return SDL_SCANCODE_F16;
            case KEY_F17: return SDL_SCANCODE_F17;
            case KEY_F18: return SDL_SCANCODE_F18;
            case KEY_F19: return SDL_SCANCODE_F19;
            case KEY_PAUSE: return SDL_SCANCODE_PAUSE;
            case KEY_INSERT: return SDL_SCANCODE_INSERT;
            case KEY_HOME: return SDL_SCANCODE_HOME;
            case KEY_PRIOR: return SDL_SCANCODE_PAGEUP;
            case KEY_DELETE: return SDL_SCANCODE_DELETE;
            case KEY_END: return SDL_SCANCODE_END;
            case KEY_NEXT: return SDL_SCANCODE_PAGEDOWN;
            case KEY_RIGHT: return SDL_SCANCODE_RIGHT;
            case KEY_LEFT: return SDL_SCANCODE_LEFT;
            case KEY_DOWN: return SDL_SCANCODE_DOWN;
            case KEY_UP: return SDL_SCANCODE_UP;
            case KEY_DIVIDE: return SDL_SCANCODE_KP_DIVIDE;
            case KEY_NUMPADENTER: return SDL_SCANCODE_KP_ENTER;
            case KEY_RCONTROL: return SDL_SCANCODE_RCTRL;
            case KEY_NUMPADCOMMA: return SDL_SCANCODE_KP_COMMA;
            case KEY_RMENU: return SDL_SCANCODE_RALT;
            case KEY_SYSRQ: return SDL_SCANCODE_SYSREQ;
            case KEY_APPS: return SDL_SCANCODE_APPLICATION;
            case KEY_POWER: return SDL_SCANCODE_POWER;
            case KEY_CLEAR: return SDL_SCANCODE_CLEAR;
            case KEY_LMETA: return SDL_SCANCODE_LGUI;
            case KEY_RMETA: return SDL_SCANCODE_RGUI;
            case KEY_SLEEP: return SDL_SCANCODE_SLEEP;
            default: return -1;
        }
    }

    public static void enableRepeatEvents(boolean b) {
        repeatEventsEnabled = b;

        if (!Display.isCreated()) return;
        if (b) {
            SDLKeyboard.SDL_StartTextInput(Display.getWindow());
        } else {
            SDLKeyboard.SDL_StopTextInput(Display.getWindow());
        }
    }

    public static boolean areRepeatEventsEnabled() {
        return repeatEventsEnabled;
    }

    public static void clearKeyStates() {
        Arrays.fill(keyStates, false);
    }

    private static class KeyEvent {
        int key;
        boolean state;
        char character;
        boolean repeat;
    }
}
