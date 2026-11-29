package com.glideclient.lwjgl;

public class LWJGLException extends RuntimeException {
    public LWJGLException(String message) {
        super(message);
    }

    public LWJGLException(String message, Throwable cause) {
        super(message, cause);
    }
}
