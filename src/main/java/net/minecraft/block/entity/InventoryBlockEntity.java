package net.minecraft.block.entity;

import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class InventoryBlockEntity extends BlockEntity implements MenuProvider, LockableMenuProvider {
    private InventoryLock lock = InventoryLock.NONE;

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.lock = InventoryLock.fromNbt(nbtCompound);
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.lock != null) {
            this.lock.writeNbt(nbtCompound);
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
    public void setLock(InventoryLock inventoryLock) {
        this.lock = inventoryLock;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }
}

