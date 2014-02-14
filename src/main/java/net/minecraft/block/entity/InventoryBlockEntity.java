package net.minecraft.block.entity;

import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class InventoryBlockEntity extends BlockEntity implements MenuProvider, LockableMenuProvider {
    private InventoryLock lock = InventoryLock.NONE;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.lock = InventoryLock.fromNbt(var1);
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        if (this.lock != null) {
            this.lock.writeNbt(var1);
        }
    }

    @Override
    public boolean isLocked() {
        return this.lock != null && !this.lock.isEmpty();
    }

    @Override
    public InventoryLock getLock() {
        return this.lock;
    }

    @Override
    public void setLock(InventoryLock var1) {
        this.lock = var1;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }
}

