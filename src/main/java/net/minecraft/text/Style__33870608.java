package net.minecraft.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Style__33870608 extends Style {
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
    public ClickEvent getClickEvent() {
        return null;
    }

    @Override
    public HoverEvent getHoverEvent() {
        return null;
    }

    @Override
    public String getInsertion() {
        return null;
    }

    @Override
    public Style setColor(Formatting var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setBold(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setItalic(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setStrikethrough(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setUnderlined(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setObfuscated(Boolean var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setClickEvent(ClickEvent var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Style setHoverEvent(HoverEvent var1) {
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

    @Override
    public Style deepCopy() {
        return this;
    }

    @Override
    public Style copy() {
        return this;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String asString() {
        return "";
    }
}

