package com.glideclient.lwjgl.opengl;

import com.glideclient.lwjgl.input.Keyboard;
import com.glideclient.lwjgl.input.Mouse;
import me.eldodebug.soar.logger.GlideLogger;
import org.lwjgl.LWJGLException;
import org.lwjgl3.PointerBuffer;
import org.lwjgl.opengl.ContextAttribs;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.sdl.SDLHints;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDL_DisplayMode;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.macosx.ObjCRuntime;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLVideo.*;

public final class Display {
    private static final long NO_HANDLE = 0L;
    private static DisplayMode displayMode = new DisplayMode(854, 480);
    private static long windowHandle;
    private static long glContext;
    private static int width = displayMode.getWidth(), height = displayMode.getHeight();
    private static int x, y;
    private static boolean resizable = true, vsync, active = true, resized, closeRequested, videoInitialized;
    private static long lastFrameTime = System.nanoTime();
    private static String title = "Minecraft";
    private static ByteBuffer[] icons;

    private Display() {}

    private static void ensureVideo() {
        if (!videoInitialized) {
            org.lwjgl.Sys.initialize();
            SDLHints.SDL_SetHint(SDLHints.SDL_HINT_MAC_BACKGROUND_APP, "0");
            SDLHints.SDL_SetHint(SDLHints.SDL_HINT_MAC_PRESS_AND_HOLD, "0");
            SDLHints.SDL_SetHint(SDLHints.SDL_HINT_VIDEO_MAC_FULLSCREEN_SPACES, "1");
            SDLHints.SDL_SetHint(SDLHints.SDL_HINT_VIDEO_MAC_FULLSCREEN_MENU_VISIBILITY, "1");
            if (!SDL_Init(SDL_INIT_VIDEO))
                throw new IllegalStateException("Unable to initialize SDL video: " + org.lwjgl.sdl.SDLError.SDL_GetError());
            activateMacOSApp();
            videoInitialized = true;
        }
    }

    public static void create() throws LWJGLException { create(new PixelFormat()); }
    public static void create(PixelFormat format) throws LWJGLException { create(format, null); }

    public static void create(PixelFormat format, ContextAttribs ignored) throws LWJGLException {
        if (isCreated()) return;
        ensureVideo();
        SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);
        SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 1);
        SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_COMPATIBILITY);
        SDL_GL_SetAttribute(SDL_GL_DEPTH_SIZE, format.getDepthBits());
        SDL_GL_SetAttribute(SDL_GL_STENCIL_SIZE, format.getStencilBits());
        SDL_GL_SetAttribute(SDL_GL_DOUBLEBUFFER, 1);
        SDL_GL_SetAttribute(SDL_GL_MULTISAMPLEBUFFERS, format.getSamples() > 0 ? 1 : 0);
        SDL_GL_SetAttribute(SDL_GL_MULTISAMPLESAMPLES, format.getSamples());

        windowHandle = SDL_CreateWindow(title, width, height, SDL_WINDOW_OPENGL | (resizable ? SDL_WINDOW_RESIZABLE : 0));
        if (windowHandle == NO_HANDLE)
            throw new LWJGLException("Unable to create SDL window: " + org.lwjgl.sdl.SDLError.SDL_GetError());
        glContext = SDL_GL_CreateContext(windowHandle);
        if (glContext == NO_HANDLE || !SDL_GL_MakeCurrent(windowHandle, glContext)) {
            destroy();
            throw new LWJGLException("Unable to create SDL OpenGL context: " + org.lwjgl.sdl.SDLError.SDL_GetError());
        }
        try {
            GLContext.useContext(glContext);
        } catch (org.lwjgl.LWJGLException error) {
            destroy();
            throw new LWJGLException("Unable to initialize LWJGL2 OpenGL bindings: " + error.getMessage());
        }
        SDL_GL_SetSwapInterval(vsync ? 1 : 0);
        applyIcon();
        SDL_ShowWindow(windowHandle);
        SDL_RaiseWindow(windowHandle);
        activateMacOSApp();
        active = true;
        resized = true;
    }

    private static void activateMacOSApp() {
        if (!System.getProperty("os.name", "").toLowerCase().contains("mac")) return;
        try {
            long objc_msgSend = ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend");
            long nsAppClass = ObjCRuntime.objc_getClass("NSApplication");
            if (nsAppClass == 0L) return;
            long nsApp = JNI.invokePPP(nsAppClass, ObjCRuntime.sel_registerName("sharedApplication"), objc_msgSend);
            if (nsApp == 0L) return;

            String appClassName = ObjCRuntime.object_getClassName(nsApp);
            long policyBefore = JNI.invokePPP(nsApp, ObjCRuntime.sel_registerName("activationPolicy"), objc_msgSend);
            boolean activeBefore = JNI.invokePPZ(nsApp, ObjCRuntime.sel_registerName("isActive"), objc_msgSend);

            if (policyBefore != 0L) {
                JNI.invokePPPZ(nsApp, ObjCRuntime.sel_registerName("setActivationPolicy:"), 0L, objc_msgSend);
            }
            long mainMenu = JNI.invokePPP(nsApp, ObjCRuntime.sel_registerName("mainMenu"), objc_msgSend);
            if (mainMenu == 0L) {
                long nsMenuClass = ObjCRuntime.objc_getClass("NSMenu");
                long nsMenuItemClass = ObjCRuntime.objc_getClass("NSMenuItem");
                if (nsMenuClass != 0L && nsMenuItemClass != 0L) {
                    long selAlloc = ObjCRuntime.sel_registerName("alloc");
                    long selInit = ObjCRuntime.sel_registerName("init");
                    long selAddItem = ObjCRuntime.sel_registerName("addItem:");
                    long selSetSubmenu = ObjCRuntime.sel_registerName("setSubmenu:");

                    mainMenu = JNI.invokePPP(JNI.invokePPP(nsMenuClass, selAlloc, objc_msgSend), selInit, objc_msgSend);
                    long appMenuItem = JNI.invokePPP(JNI.invokePPP(nsMenuItemClass, selAlloc, objc_msgSend), selInit, objc_msgSend);
                    long appMenu = JNI.invokePPP(JNI.invokePPP(nsMenuClass, selAlloc, objc_msgSend), selInit, objc_msgSend);
                    JNI.invokePPPV(appMenuItem, selSetSubmenu, appMenu, objc_msgSend);
                    JNI.invokePPPV(mainMenu, selAddItem, appMenuItem, objc_msgSend);
                    JNI.invokePPPV(nsApp, ObjCRuntime.sel_registerName("setMainMenu:"), mainMenu, objc_msgSend);
                }
            }
            JNI.invokePPV(nsApp, ObjCRuntime.sel_registerName("finishLaunching"), objc_msgSend);
            JNI.invokePPV(nsApp, ObjCRuntime.sel_registerName("activate"), objc_msgSend);
            JNI.invokePPV(nsApp, ObjCRuntime.sel_registerName("activateIgnoringOtherApps:"), true, objc_msgSend);

            long policyAfter = JNI.invokePPP(nsApp, ObjCRuntime.sel_registerName("activationPolicy"), objc_msgSend);
            boolean activeAfter = JNI.invokePPZ(nsApp, ObjCRuntime.sel_registerName("isActive"), objc_msgSend);
            GlideLogger.info("[Display/macOS] appClass=" + appClassName
                    + " policy=" + policyBefore + "->" + policyAfter
                    + " active=" + activeBefore + "->" + activeAfter
                    + " mainMenu=" + mainMenu
                    + " thread=" + Thread.currentThread().getName());
        } catch (Throwable t) {
            GlideLogger.error("[Display/macOS] Failed to activate NSApplication", t);
        }
    }

    public static void update() {
        if (!isCreated()) return;
        resized = false;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            SDL_Event event = SDL_Event.malloc(stack);
            while (SDL_PollEvent(event)) {
                switch (event.type()) {
                    case SDL_EVENT_QUIT:
                    case SDL_EVENT_WINDOW_CLOSE_REQUESTED: closeRequested = true; break;
                    case SDL_EVENT_WINDOW_RESIZED:
                    case SDL_EVENT_WINDOW_PIXEL_SIZE_CHANGED:
                        width = event.window().data1(); height = event.window().data2(); resized = true; break;
                    case SDL_EVENT_WINDOW_FOCUS_GAINED:
                    case SDL_EVENT_WINDOW_RESTORED:
                        active = true;
                        Mouse.onFocusChanged(true);
                        break;
                    case SDL_EVENT_WINDOW_FOCUS_LOST:
                    case SDL_EVENT_WINDOW_MINIMIZED:
                        active = false;
                        Keyboard.clearKeyStates();
                        Mouse.onFocusChanged(false);
                        break;
                    case SDL_EVENT_MOUSE_BUTTON_DOWN:
                        if (!active || (SDL_GetWindowFlags(windowHandle) & SDL_WINDOW_INPUT_FOCUS) == 0) {
                            SDL_RaiseWindow(windowHandle);
                        }
                        break;
                }
                Keyboard.handle(event);
                Mouse.handle(event);
            }
        }
        SDL_GL_SwapWindow(windowHandle);
    }

    public static void sync(int fps) {
        if (fps <= 0) return;
        long remaining = 1_000_000_000L / fps - (System.nanoTime() - lastFrameTime);
        if (remaining > 0) try {
            Thread.sleep(remaining / 1_000_000L, (int) (remaining % 1_000_000L));
        } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        lastFrameTime = System.nanoTime();
    }

    public static void destroy() {
        if (glContext != NO_HANDLE) { SDL_GL_DestroyContext(glContext); glContext = NO_HANDLE; }
        if (windowHandle != NO_HANDLE) {
            SDLKeyboard.SDL_StopTextInput(windowHandle);
            SDL_DestroyWindow(windowHandle);
            windowHandle = NO_HANDLE;
        }
        if (videoInitialized) { SDL_Quit(); videoInitialized = false; }
    }

    public static DisplayMode[] getAvailableDisplayModes() {
        ensureVideo();
        PointerBuffer modes = SDL_GetFullscreenDisplayModes(0);
        if (modes == null) return new DisplayMode[0];
        try {
            DisplayMode[] result = new DisplayMode[modes.remaining()];
            for (int i = 0; i < result.length; i++) result[i] = DisplayMode.wrapSDL(SDL_DisplayMode.create(modes.get(i)));
            return result;
        } finally { org.lwjgl.sdl.SDLStdinc.SDL_free(modes); }
    }

    public static DisplayMode getDesktopDisplayMode() {
        ensureVideo();
        SDL_DisplayMode mode = SDL_GetDesktopDisplayMode(0);
        return mode == null ? new DisplayMode(800, 600) : new DisplayMode(mode.w(), mode.h(), 32, (int) mode.refresh_rate());
    }
    public static DisplayMode getDisplayMode() {
        ensureVideo();
        SDL_DisplayMode mode = SDL_GetCurrentDisplayMode(0);
        return mode == null ? getDesktopDisplayMode() : new DisplayMode(mode.w(), mode.h(), 32, (int) mode.refresh_rate());
    }

    public static void setDisplayMode(DisplayMode mode) {
        displayMode = mode; width = mode.getWidth(); height = mode.getHeight();
        if (isCreated()) SDL_SetWindowSize(windowHandle, width, height);
    }
    public static void setVSyncEnabled(boolean enabled) { vsync = enabled; if (isCreated()) SDL_GL_SetSwapInterval(enabled ? 1 : 0); }

    public static int setIcon(ByteBuffer[] value) {
        icons = value;
        if (isCreated()) applyIcon();
        return 0;
    }

    private static void applyIcon() {
        if (icons == null || icons.length == 0) return;
        ByteBuffer icon = icons[icons.length - 1].duplicate();
        int pixels = icon.remaining() / 4, side = (int) Math.sqrt(pixels);
        if (side <= 0 || side * side != pixels) return;
        try (org.lwjgl.sdl.SDL_Surface surface = org.lwjgl.sdl.SDLSurface.SDL_CreateSurfaceFrom(side, side,
                org.lwjgl.sdl.SDLPixels.SDL_PIXELFORMAT_ARGB8888, icon, side * 4)) {
            if (surface != null) SDL_SetWindowIcon(windowHandle, surface);
        }
    }

    public static void setFullscreen(boolean enabled) {
        if (!isCreated()) return;
        if (enabled) {
            SDL_SetWindowFullscreenMode(windowHandle, null);
        }
        SDL_SetWindowFullscreen(windowHandle, enabled);
    }
    public static boolean isActive() { return isCreated() && active; }
    public static boolean isCreated() { return windowHandle != NO_HANDLE; }
    public static boolean exists() { return isCreated(); }
    public static boolean isCloseRequested() { return closeRequested; }
    public static int getWidth() { return width; }
    public static int getHeight() { return height; }
    public static boolean wasResized() { return resized; }
    public static long getWindow() { return windowHandle; }
    public static void setResizable(boolean value) { resizable = value; if (isCreated()) SDL_SetWindowResizable(windowHandle, value); }
    public static void setTitle(String value) { title = value; if (isCreated()) SDL_SetWindowTitle(windowHandle, value); }
    public static int getX() { updatePosition(); return x; }
    public static int getY() { updatePosition(); return y; }
    public static void setLocation(int newX, int newY) { x = newX; y = newY; if (isCreated()) SDL_SetWindowPosition(windowHandle, newX, newY); }

    private static void updatePosition() {
        if (!isCreated()) return;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer px = stack.mallocInt(1), py = stack.mallocInt(1);
            SDL_GetWindowPosition(windowHandle, px, py); x = px.get(0); y = py.get(0);
        }
    }
}
