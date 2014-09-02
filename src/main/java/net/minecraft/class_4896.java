package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.util.Formatting;

final class class_4896 extends Style {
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
    public Style setFormatting(Formatting var1) {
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
    public Style setUnderline(Boolean var1) {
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

