package net.minecraft.util.collection;

class class_836 {
    final long field_3081;
    Object field_3082;
    class_836 field_3083;
    final int field_3084;

    class_836(int var1, long var2, Object var4, class_836 var5) {
        this.field_3082 = var4;
        this.field_3083 = var5;
        this.field_3081 = var2;
        this.field_3084 = var1;
    }

    public final long method_2331() {
        return this.field_3081;
    }

    public final Object method_2332() {
        return this.field_3082;
    }

    @Override
    public final boolean equals(Object var1) {
        if (!(var1 instanceof class_836)) {
            return false;
        }

        class_836 var2 = (class_836)var1;
        Long var3 = this.method_2331();
        Long var4 = var2.method_2331();
        if (var3 == var4 || var3 != null && var3.equals(var4)) {
            Object var5 = this.method_2332();
            Object var6 = var2.method_2332();
            if (var5 == var6 || var5 != null && var5.equals(var6)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public final int hashCode() {
        return LongObjectStorage.method_2329(this.field_3081);
    }

    @Override
    public final String toString() {
        return this.method_2331() + "=" + this.method_2332();
    }
}

