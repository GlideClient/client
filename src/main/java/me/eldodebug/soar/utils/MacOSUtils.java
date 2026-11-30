package me.eldodebug.soar.utils;

import java.awt.Image;
import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;

import javax.imageio.ImageIO;

import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.macosx.ObjCRuntime;

import net.minecraft.util.Util;

public class MacOSUtils {

    public static void setDockIcon(String path){

        if(Util.getOSType() != Util.EnumOS.OSX) return;  // Redundant check
        try (InputStream icon = MacOSUtils.class.getResourceAsStream(path)) { // you could probably use resource location but users can then change it with a TexturePack
            if (icon != null) {
                Class<?> appClass = Class.forName("com.apple.eawt.Application");
                appClass.getMethod("setDockIconImage", Image.class).invoke(appClass.getMethod("getApplication").invoke(null), ImageIO.read(icon));
            } else {
                System.err.println("[ MacOS Utils ] Icon file could not be found");
            }
        } catch (Exception e) {
            System.err.println("[ MacOS Utils ] Error setting dock icon: " + e.getMessage());
        }
    }

    public static boolean copyPngToClipboard(File file) {
        if (Util.getOSType() != Util.EnumOS.OSX || file == null || !file.exists()) {
            return false;
        }

        ByteBuffer dataBuf = null;
        ByteBuffer typeBuf = null;
        long pool = 0L;
        long objcMsgSend = 0L;

        try {
            byte[] pngBytes = Files.readAllBytes(file.toPath());
            if (pngBytes.length == 0) {
                return false;
            }

            objcMsgSend = ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend");
            long nsAutoreleasePool = ObjCRuntime.objc_getClass("NSAutoreleasePool");
            long nsDataClass = ObjCRuntime.objc_getClass("NSData");
            long nsStringClass = ObjCRuntime.objc_getClass("NSString");
            long nsPasteboardClass = ObjCRuntime.objc_getClass("NSPasteboard");

            if (objcMsgSend == 0L || nsAutoreleasePool == 0L || nsDataClass == 0L
                    || nsStringClass == 0L || nsPasteboardClass == 0L) {
                return false;
            }

            pool = JNI.invokePPP(nsAutoreleasePool, ObjCRuntime.sel_getUid("new"), objcMsgSend);

            dataBuf = MemoryUtil.memAlloc(pngBytes.length);
            dataBuf.put(pngBytes).flip();
            long nsData = JNI.invokePPPPP(
                    nsDataClass,
                    ObjCRuntime.sel_getUid("dataWithBytes:length:"),
                    MemoryUtil.memAddress(dataBuf),
                    pngBytes.length,
                    objcMsgSend
            );

            typeBuf = MemoryUtil.memUTF8("public.png", true);
            long pngType = JNI.invokePPPP(
                    nsStringClass,
                    ObjCRuntime.sel_getUid("stringWithUTF8String:"),
                    MemoryUtil.memAddress(typeBuf),
                    objcMsgSend
            );

            long pasteboard = JNI.invokePPP(
                    nsPasteboardClass,
                    ObjCRuntime.sel_getUid("generalPasteboard"),
                    objcMsgSend
            );

            if (nsData == 0L || pngType == 0L || pasteboard == 0L) {
                return false;
            }

            JNI.invokePPP(pasteboard, ObjCRuntime.sel_getUid("clearContents"), objcMsgSend);
            return JNI.invokePPPPZ(
                    pasteboard,
                    ObjCRuntime.sel_getUid("setData:forType:"),
                    nsData,
                    pngType,
                    objcMsgSend
            );
        } catch (Throwable t) {
            System.err.println("[ MacOS Utils ] Error copying PNG to clipboard: " + t.getMessage());
            return false;
        } finally {
            if (typeBuf != null) {
                MemoryUtil.memFree(typeBuf);
            }
            if (dataBuf != null) {
                MemoryUtil.memFree(dataBuf);
            }
            if (pool != 0L && objcMsgSend != 0L) {
                JNI.invokePPV(pool, ObjCRuntime.sel_getUid("drain"), objcMsgSend);
            }
        }
    }

}
