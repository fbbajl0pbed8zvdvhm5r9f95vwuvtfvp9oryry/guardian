package net.minecraft.resource;

public class IdentifierException extends RuntimeException {
    public IdentifierException(String string) {
        super(string);
    }

    public IdentifierException(String string, Throwable throwable) {
        super(string, throwable);
    }
}

