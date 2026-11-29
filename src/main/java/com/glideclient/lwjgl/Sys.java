package com.glideclient.lwjgl;

import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedExceptionAction;

public class Sys {
    public static String getVersion() {
        return "3.4.1";
    }

    public static long getTime() {
        return System.nanoTime();
    }

    public static long getTimerResolution() {
        return 1000000000L;
    }

    public static boolean openURL(String url) {
        try {
            final Class<?> serviceManagerClass = Class.forName("javax.jnlp.ServiceManager");
            //noinspection removal
            Method lookupMethod = AccessController.doPrivileged((PrivilegedExceptionAction<Method>) () -> serviceManagerClass.getMethod("lookup", String.class));
            Object basicService = lookupMethod.invoke(serviceManagerClass, new Object[]{"javax.jnlp.BasicService"});
            final Class<?> basicServiceClass = Class.forName("javax.jnlp.BasicService");
            //noinspection removal
            Method showDocumentMethod = AccessController.doPrivileged((PrivilegedExceptionAction<Method>) () -> basicServiceClass.getMethod("showDocument", URL.class));
            try {
                Boolean ret = (Boolean) showDocumentMethod.invoke(basicService, new URL(url));
                return ret;
            } catch (MalformedURLException e) {
                e.printStackTrace(System.err);
                return false;
            }
        } catch (Exception ue) {
            try {
                Class<?> desktopClass = Class.forName("java.awt.Desktop");
                Method getDesktopMethod = desktopClass.getMethod("getDesktop", new Class[0]);
                Object desktop = getDesktopMethod.invoke(null, new Object[0]);
                Method browseMethod = desktopClass.getMethod("browse", new Class[]{URL.class});
                browseMethod.invoke(desktop, new Object[]{new URL(url)});
                return true;
            } catch (Exception e) {
                e.printStackTrace(System.err);
                return false;
            }
        }
    }
}
