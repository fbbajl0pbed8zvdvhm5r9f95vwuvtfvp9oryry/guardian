package net.minecraft.util;

class Int2ObjectHashMap__Node {
    final int key;
    Object value;
    Int2ObjectHashMap__Node next;
    final int hash;

    Int2ObjectHashMap__Node(int var1, int var2, Object var3, Int2ObjectHashMap__Node var4) {
        this.value = var3;
        this.next = var4;
        this.key = var2;
        this.hash = var1;
    }

    public final int getKey() {
        return this.key;
    }

    public final Object getValue() {
        return this.value;
    }

    @Override
    public final boolean equals(Object var1) {
        if (!(var1 instanceof Int2ObjectHashMap__Node)) {
            return false;
        }

        Int2ObjectHashMap__Node var2 = (Int2ObjectHashMap__Node)var1;
        Integer var3 = this.getKey();
        Integer var4 = var2.getKey();
        if (var3 == var4 || var3 != null && var3.equals(var4)) {
            Object var5 = this.getValue();
            Object var6 = var2.getValue();
            if (var5 == var6 || var5 != null && var5.equals(var6)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public final int hashCode() {
        return Int2ObjectHashMap.syntheticGetHash(this.key);
    }

    @Override
    public final String toString() {
        return this.getKey() + "=" + this.getValue();
    }
}

