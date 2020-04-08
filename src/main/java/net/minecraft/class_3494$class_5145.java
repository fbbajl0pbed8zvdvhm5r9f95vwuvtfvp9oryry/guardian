package net.minecraft;

import net.minecraft.tag.Tag;

public class class_3494$class_5145 {
    private final Tag.Entry field_23805;
    private final String field_23806;

    private class_3494$class_5145(Tag.Entry entry, String string) {
        this.field_23805 = entry;
        this.field_23806 = string;
    }

    public Tag.Entry method_27067() {
        return this.field_23805;
    }

    @Override
    public String toString() {
        return this.field_23805.toString() + " (from " + this.field_23806 + ")";
    }
}

