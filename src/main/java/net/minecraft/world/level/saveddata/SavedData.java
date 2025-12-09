package net.minecraft.world.level.saveddata;

public abstract class SavedData {
    private boolean dirty;

    /**
     * Marks this {@code SavedData} dirty, to be saved to disk when the level next saves.
     */
    public void setDirty() {
        this.setDirty(true);
    }

    /**
     * Sets the dirty state of this {@code SavedData}, whether it needs saving to disk.
     */
    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    /**
     * Whether this {@code SavedData} needs saving to disk.
     */
    public boolean isDirty() {
        return this.dirty;
    }
}

