package net.minecraft.block.entity;

import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.nbt.NbtCompound;

public abstract class InventoryBlockEntity extends BlockEntity implements LockableMenuProvider {
    private InventoryLock lock = InventoryLock.NONE;

    protected InventoryBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.lock = InventoryLock.fromNbt(nbtCompound);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.lock != null) {
            this.lock.writeNbt(nbtCompound);
        }

        return nbtCompound;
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
}

