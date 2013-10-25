package net.minecraft.text;

public class LiteralText extends BaseText {
    private final String string;

    public LiteralText(String var1) {
        this.string = var1;
    }

    public String getRawString() {
        return this.string;
    }

    @Override
    public String computeValue() {
        return this.string;
    }

    public LiteralText copy() {
        LiteralText var1 = new LiteralText(this.string);
        var1.setStyle(this.getStyle().deepCopy());

        for (Text var3 : this.getSiblings()) {
            var1.append(var3.copy());
        }

        return var1;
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

