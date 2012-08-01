package net.minecraft.world;

import net.minecraft.nbt.NbtCompound;

public abstract class PersistentState {
    public final String id;
    private boolean dirty;

    public PersistentState(String var1) {
        this.id = var1;
    }

    public abstract void fromNbt(NbtCompound nbt);

    public abstract void toNbt(NbtCompound nbt);

    public void markDirty() {
        this.setDirty(true);
    }

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }

    public boolean isDirty() {
        return this.dirty;
    }
}

