package net.minecraft.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Style {
    private Style parent;
    private Formatting color;
    private Boolean bold;
    private Boolean italic;
    private Boolean underlined;
    private Boolean strikethrough;
    private Boolean obfuscated;
    private static final Style ROOT = new Style__9513581();

    public Formatting getColor() {
        return this.color == null ? this.getParent().getColor() : this.color;
    }

    public boolean isBold() {
        return this.bold == null ? this.getParent().isBold() : this.bold;
    }

    public boolean isItalic() {
        return this.italic == null ? this.getParent().isItalic() : this.italic;
    }

    public boolean isStrikethrough() {
        return this.strikethrough == null ? this.getParent().isStrikethrough() : this.strikethrough;
    }

    public boolean isUnderlined() {
        return this.underlined == null ? this.getParent().isUnderlined() : this.underlined;
    }

    public boolean isObfuscated() {
        return this.obfuscated == null ? this.getParent().isObfuscated() : this.obfuscated;
    }

    public boolean isEmpty() {
        return this.bold == null
            && this.italic == null
            && this.strikethrough == null
            && this.underlined == null
            && this.obfuscated == null
            && this.color == null;
    }

    public Style setColor(Formatting var1) {
        this.color = var1;
        return this;
    }

    public Style setItalic(Boolean var1) {
        this.italic = var1;
        return this;
    }

    public Style setParent(Style var1) {
        this.parent = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public String asString() {
        if (this.isEmpty()) {
            return this.parent != null ? this.parent.asString() : "";
        }

        StringBuilder var1 = new StringBuilder();
        if (this.color != null) {
            var1.append(this.color);
        } else {
            var1.append(Formatting.RESET);
        }

        if (this.bold != null) {
            var1.append(Formatting.BOLD);
        }

        if (this.italic != null) {
            var1.append(Formatting.ITALIC);
        }

        if (this.underlined != null) {
            var1.append(Formatting.UNDERLINE);
        }

        if (this.obfuscated != null) {
            var1.append(Formatting.OBFUSCATED);
        }

        if (this.strikethrough != null) {
            var1.append(Formatting.STRIKETHROUGH);
        }

        return var1.toString();
    }

    private Style getParent() {
        return this.parent == null ? ROOT : this.parent;
    }

    @Override
    public String toString() {
        return "Style{hasParent="
            + (this.parent != null)
            + ", color="
            + this.color
            + ", bold="
            + this.bold
            + ", italic="
            + this.italic
            + ", underlined="
            + this.underlined
            + ", obfuscated="
            + this.obfuscated
            + '}';
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof Style)) {
            return false;
        }

        Style var2 = (Style)var1;
        return this.isBold() == var2.isBold()
            && this.getColor() == var2.getColor()
            && this.isItalic() == var2.isItalic()
            && this.isObfuscated() == var2.isObfuscated()
            && this.isStrikethrough() == var2.isStrikethrough()
            && this.isUnderlined() == var2.isUnderlined();
    }

    @Override
    public int hashCode() {
        int var1 = this.color.hashCode();
        var1 = 31 * var1 + this.bold.hashCode();
        var1 = 31 * var1 + this.italic.hashCode();
        var1 = 31 * var1 + this.underlined.hashCode();
        var1 = 31 * var1 + this.strikethrough.hashCode();
        return 31 * var1 + this.obfuscated.hashCode();
    }

    public void set(Style var1) {
        this.bold = var1.bold;
        this.italic = var1.italic;
        this.strikethrough = var1.strikethrough;
        this.underlined = var1.underlined;
        this.obfuscated = var1.obfuscated;
        this.color = var1.color;
    }
}

