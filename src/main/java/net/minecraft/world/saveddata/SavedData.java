package net.minecraft.world.saveddata;

import net.minecraft.nbt.NbtCompound;

public abstract class SavedData {
    private final String id;
    private boolean dirty;

    public SavedData(String string) {
        this.id = string;
    }

    public abstract void readNbt(NbtCompound nbtCompound);

    public abstract NbtCompound writeNbt(NbtCompound nbtCompound);

    public void markDirty() {
        this.setDirty(true);
    }

    public void setDirty(boolean bl) {
        this.dirty = bl;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public String getId() {
        return this.id;
    }
}

