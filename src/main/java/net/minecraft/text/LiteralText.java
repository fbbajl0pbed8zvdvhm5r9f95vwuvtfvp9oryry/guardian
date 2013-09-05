package net.minecraft.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class LiteralText extends BaseText {
    private final String string;

    public LiteralText(String var1) {
        this.string = var1;
    }

    public String getRawString() {
        return this.string;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.string);
        var1.append(super.getString());
        return var1.toString();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getFormattedString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.getStyle().asString());
        var1.append(this.string);
        var1.append(super.getFormattedString());
        return var1.toString();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof LiteralText)) {
            return false;
        }

        LiteralText var2 = (LiteralText)var1;
        return this.string.equals(var2.getRawString()) && super.equals(var1);
    }

    @Override
    public String toString() {
        return "TextComponent{text='" + this.string + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

