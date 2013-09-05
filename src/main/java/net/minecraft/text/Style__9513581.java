package net.minecraft.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Style__9513581 extends Style {
    @Override
    public Formatting getColor() {
        return null;
    }

    @Override
    public boolean isBold() {
        return false;
    }

    @Override
    public boolean isItalic() {
        return false;
    }

    @Override
    public boolean isStrikethrough() {
        return false;
    }

    @Override
    public boolean isUnderlined() {
        return false;
    }

    @Override
    public boolean isObfuscated() {
        return false;
    }

    @Override
    public Style setColor(Formatting var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setItalic(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setParent(Style var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        return "Style.ROOT";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String asString() {
        return "";
    }
}

