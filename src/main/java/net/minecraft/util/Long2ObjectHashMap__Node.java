package net.minecraft.util;

class Long2ObjectHashMap__Node {
    final long key;
    Object value;
    Long2ObjectHashMap__Node next;
    final int hash;

    Long2ObjectHashMap__Node(int var1, long var2, Object var4, Long2ObjectHashMap__Node var5) {
        this.value = var4;
        this.next = var5;
        this.key = var2;
        this.hash = var1;
    }

    public final long getKey() {
        return this.key;
    }

    public final Object getValue() {
        return this.value;
    }

    @Override
    public final boolean equals(Object var1) {
        if (!(var1 instanceof Long2ObjectHashMap__Node)) {
            return false;
        }

        Long2ObjectHashMap__Node var2 = (Long2ObjectHashMap__Node)var1;
        Long var3 = this.getKey();
        Long var4 = var2.getKey();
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
        return Long2ObjectHashMap.getKey(this.key);
    }

    @Override
    public final String toString() {
        return this.getKey() + "=" + this.getValue();
    }
}

