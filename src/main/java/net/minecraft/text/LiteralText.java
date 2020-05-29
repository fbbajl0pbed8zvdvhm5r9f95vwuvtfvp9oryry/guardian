package net.minecraft.text;

import javax.annotation.Nullable;
import net.minecraft.util.Language;

public class LiteralText extends BaseText {
    public static final Text EMPTY = new LiteralText("");
    private final String string;
    @Nullable
    private Language field_25315;
    private String field_25316;

    public LiteralText(String string) {
        this.string = string;
        this.field_25316 = string;
    }

    public String getRawString() {
        return this.string;
    }

    @Override
    public String asString() {
        if (this.string.isEmpty()) {
            return this.string;
        }

        Language language = Language.getInstance();
        if (this.field_25315 != language) {
            this.field_25316 = language.method_29426(this.string, false);
            this.field_25315 = language;
        }

        return this.field_25316;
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

