package net.minecraft;

public class ResourceLocationException extends RuntimeException {
    public ResourceLocationException(String error) {
        super(error);
    }

    public ResourceLocationException(String message, Throwable cause) {
        super(message, cause);
    }
}

