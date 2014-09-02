package net.minecraft.text;

public class SelectorText extends BaseText {
    private final String pattern;

    public SelectorText(String var1) {
        this.pattern = var1;
    }

    public String getPattern() {
        return this.pattern;
    }

    @Override
    public String computeValue() {
        return this.pattern;
    }

    public SelectorText copy() {
        SelectorText var1 = new SelectorText(this.pattern);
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

        if (!(var1 instanceof SelectorText)) {
            return false;
        }

        SelectorText var2 = (SelectorText)var1;
        return this.pattern.equals(var2.pattern) && super.equals(var1);
    }

    @Override
    public String toString() {
        return "SelectorComponent{pattern='" + this.pattern + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

