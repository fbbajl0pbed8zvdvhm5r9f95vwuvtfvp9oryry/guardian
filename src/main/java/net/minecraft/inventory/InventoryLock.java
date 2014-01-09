package net.minecraft.inventory;

import net.minecraft.nbt.NbtCompound;

public class InventoryLock {
    public static final InventoryLock NONE = new InventoryLock("");
    private final String key;

    public InventoryLock(String var1) {
        this.key = var1;
    }

    public boolean isEmpty() {
        return this.key == null || this.key.isEmpty();
    }

    public String getKey() {
        return this.key;
    }

    public void writeNbt(NbtCompound var1) {
        var1.putString("Lock", this.key);
    }

    public static InventoryLock fromNbt(NbtCompound var0) {
        if (var0.contains("Lock", 8)) {
            String var1 = var0.getString("Lock");
            return new InventoryLock(var1);
        } else {
            return NONE;
        }
    }
}

