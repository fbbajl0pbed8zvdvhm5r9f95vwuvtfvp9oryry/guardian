package net.minecraft.util.collection;

class class_834 {
    final int field_3072;
    Object field_3073;
    class_834 field_3074;
    final int field_3075;

    class_834(int var1, int var2, Object var3, class_834 var4) {
        this.field_3073 = var3;
        this.field_3074 = var4;
        this.field_3072 = var2;
        this.field_3075 = var1;
    }

    public final int method_2315() {
        return this.field_3072;
    }

    public final Object method_2316() {
        return this.field_3073;
    }

    @Override
    public final boolean equals(Object var1) {
        if (!(var1 instanceof class_834)) {
            return false;
        }

        class_834 var2 = (class_834)var1;
        Integer var3 = this.method_2315();
        Integer var4 = var2.method_2315();
        if (var3 == var4 || var3 != null && var3.equals(var4)) {
            Object var5 = this.method_2316();
            Object var6 = var2.method_2316();
            if (var5 == var6 || var5 != null && var5.equals(var6)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public final int hashCode() {
        return IntObjectStorage.method_2312(this.field_3072);
    }

    @Override
    public final String toString() {
        return this.method_2315() + "=" + this.method_2316();
    }
}

