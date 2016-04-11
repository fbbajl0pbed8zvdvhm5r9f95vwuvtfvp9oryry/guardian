package net.minecraft.inventory;

import javax.annotation.concurrent.Immutable;
import net.minecraft.nbt.NbtCompound;

@Immutable
public class InventoryLock {
    public static final InventoryLock NONE = new InventoryLock("");
    private final String key;

    public InventoryLock(String string) {
        this.key = string;
    }

    public boolean isEmpty() {
        return this.key == null || this.key.isEmpty();
    }

    public String getKey() {
        return this.key;
    }

    public void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Lock", this.key);
    }

    public static InventoryLock fromNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Lock", 8)) {
            String string = nbtCompound.getString("Lock");
            return new InventoryLock(string);
        } else {
            return NONE;
        }
    }
}

