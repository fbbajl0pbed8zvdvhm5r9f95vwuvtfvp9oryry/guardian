package net.minecraft.inventory;

import javax.annotation.concurrent.Immutable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

@Immutable
public class InventoryLock {
    public static final InventoryLock NONE = new InventoryLock("");
    private final String key;

    public InventoryLock(String string) {
        this.key = string;
    }

    public boolean isEmpty(ItemStack itemStack) {
        return this.key.isEmpty() || !itemStack.isEmpty() && itemStack.hasCustomHoverName() && this.key.equals(itemStack.getHoverName().getString());
    }

    public void writeNbt(NbtCompound nbtCompound) {
        if (!this.key.isEmpty()) {
            nbtCompound.putString("Lock", this.key);
        }
    }

    public static InventoryLock fromNbt(NbtCompound nbtCompound) {
        return nbtCompound.contains("Lock", 8) ? new InventoryLock(nbtCompound.getString("Lock")) : NONE;
    }
}

