package net.minecraft.text;

public class LiteralText extends BaseText {
    public static final Text EMPTY = new LiteralText("");
    private final String string;

    public LiteralText(String string) {
        this.string = string;
    }

    public String getRawString() {
        return this.string;
    }

    @Override
    public String asString() {
        return this.string;
    }

    public LiteralText copy() {
        LiteralText literalText = new LiteralText(this.string);
        literalText.setStyle(this.getStyle());
        return literalText;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof LiteralText)) {
            return false;
        }

        LiteralText literalText = (LiteralText)obj;
        return this.string.equals(literalText.getRawString()) && super.equals(obj);
    }

    @Override
    public String toString() {
        return "TextComponent{text='" + this.string + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

