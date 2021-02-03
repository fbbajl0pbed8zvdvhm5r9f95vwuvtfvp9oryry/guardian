package net.minecraft;

public enum class_1297$class_5799 {
    field_28630(false, false),
    field_28631(true, false),
    field_28632(false, true),
    field_28633(true, true);

    final boolean field_28634;
    final boolean field_28635;

    class_1297$class_5799(boolean bl, boolean bl2) {
        this.field_28634 = bl;
        this.field_28635 = bl2;
    }

    public boolean method_33576() {
        return this.field_28635 || this.field_28634;
    }

    public boolean method_33577() {
        return this.field_28635;
    }

    public boolean method_33578() {
        return this.field_28634;
    }
}

