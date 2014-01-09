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
    private ClickEvent clickEvent;
    private HoverEvent hoverEvent;
    private String insertion;
    private static final Style ROOT = new Style__33870608();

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
            && this.color == null
            && this.clickEvent == null
            && this.hoverEvent == null;
    }

    public ClickEvent getClickEvent() {
        return this.clickEvent == null ? this.getParent().getClickEvent() : this.clickEvent;
    }

    public HoverEvent getHoverEvent() {
        return this.hoverEvent == null ? this.getParent().getHoverEvent() : this.hoverEvent;
    }

    public String getInsertion() {
        return this.insertion == null ? this.getParent().getInsertion() : this.insertion;
    }

    public Style setColor(Formatting var1) {
        this.color = var1;
        return this;
    }

    public Style setBold(Boolean var1) {
        this.bold = var1;
        return this;
    }

    public Style setItalic(Boolean var1) {
        this.italic = var1;
        return this;
    }

    public Style setStrikethrough(Boolean var1) {
        this.strikethrough = var1;
        return this;
    }

    public Style setUnderlined(Boolean var1) {
        this.underlined = var1;
        return this;
    }

    public Style setObfuscated(Boolean var1) {
        this.obfuscated = var1;
        return this;
    }

    public Style setClickEvent(ClickEvent var1) {
        this.clickEvent = var1;
        return this;
    }

    public Style setHoverEvent(HoverEvent var1) {
        this.hoverEvent = var1;
        return this;
    }

    public Style setInsertion(String var1) {
        this.insertion = var1;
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
        if (this.getColor() != null) {
            var1.append(this.getColor());
        }

        if (this.isBold()) {
            var1.append(Formatting.BOLD);
        }

        if (this.isItalic()) {
            var1.append(Formatting.ITALIC);
        }

        if (this.isUnderlined()) {
            var1.append(Formatting.UNDERLINE);
        }

        if (this.isObfuscated()) {
            var1.append(Formatting.OBFUSCATED);
        }

        if (this.isStrikethrough()) {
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
            + ", clickEvent="
            + this.getClickEvent()
            + ", hoverEvent="
            + this.getHoverEvent()
            + ", insertion="
            + this.getInsertion()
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
            && this.isUnderlined() == var2.isUnderlined()
            && (this.getClickEvent() != null ? this.getClickEvent().equals(var2.getClickEvent()) : var2.getClickEvent() == null)
            && (this.getHoverEvent() != null ? this.getHoverEvent().equals(var2.getHoverEvent()) : var2.getHoverEvent() == null)
            && (this.getInsertion() != null ? this.getInsertion().equals(var2.getInsertion()) : var2.getInsertion() == null);
    }

    @Override
    public int hashCode() {
        int var1 = this.color.hashCode();
        var1 = 31 * var1 + this.bold.hashCode();
        var1 = 31 * var1 + this.italic.hashCode();
        var1 = 31 * var1 + this.underlined.hashCode();
        var1 = 31 * var1 + this.strikethrough.hashCode();
        var1 = 31 * var1 + this.obfuscated.hashCode();
        var1 = 31 * var1 + this.clickEvent.hashCode();
        var1 = 31 * var1 + this.hoverEvent.hashCode();
        return 31 * var1 + this.insertion.hashCode();
    }

    public Style deepCopy() {
        Style var1 = new Style();
        var1.bold = this.bold;
        var1.italic = this.italic;
        var1.strikethrough = this.strikethrough;
        var1.underlined = this.underlined;
        var1.obfuscated = this.obfuscated;
        var1.color = this.color;
        var1.clickEvent = this.clickEvent;
        var1.hoverEvent = this.hoverEvent;
        var1.parent = this.parent;
        var1.insertion = this.insertion;
        return var1;
    }

    public Style copy() {
        Style var1 = new Style();
        var1.setBold(this.isBold());
        var1.setItalic(this.isItalic());
        var1.setStrikethrough(this.isStrikethrough());
        var1.setUnderlined(this.isUnderlined());
        var1.setObfuscated(this.isObfuscated());
        var1.setColor(this.getColor());
        var1.setClickEvent(this.getClickEvent());
        var1.setHoverEvent(this.getHoverEvent());
        var1.setInsertion(this.getInsertion());
        return var1;
    }
}

