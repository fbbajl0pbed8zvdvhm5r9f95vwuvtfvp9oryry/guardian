package net.minecraft.network.chat;

public class TranslatableFormatException extends IllegalArgumentException {
    public TranslatableFormatException(TranslatableComponent component, String error) {
        super(String.format("Error parsing: %s: %s", component, error));
    }

    public TranslatableFormatException(TranslatableComponent component, int invalidIndex) {
        super(String.format("Invalid index %d requested for %s", invalidIndex, component));
    }

    public TranslatableFormatException(TranslatableComponent component, Throwable cause) {
        super(String.format("Error while parsing: %s", component), cause);
    }
}

