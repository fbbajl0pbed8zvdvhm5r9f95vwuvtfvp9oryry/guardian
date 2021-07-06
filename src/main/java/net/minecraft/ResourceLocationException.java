package net.minecraft;

public class ResourceLocationException extends RuntimeException {
    public ResourceLocationException(String message) {
        super(message);
    }

    public ResourceLocationException(String message, Throwable cause) {
        super(message, cause);
    }
}

