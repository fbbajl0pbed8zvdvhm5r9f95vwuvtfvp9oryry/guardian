package net.minecraft.world.level.saveddata;

import java.io.File;
import java.io.IOException;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class SavedData {
    private static final Logger LOGGER = LogManager.getLogger();
    private boolean dirty;

    public abstract CompoundTag save(CompoundTag compound);

    /**
     * Marks this MapDataBase dirty, to be saved to disk when the level next saves.
     */
    public void setDirty() {
        this.setDirty(true);
    }

    /**
     * Sets the dirty state of this MapDataBase, whether it needs saving to disk.
     */
    public void setDirty(boolean isDirty) {
        this.dirty = isDirty;
    }

    /**
     * Whether this MapDataBase needs saving to disk.
     */
    public boolean isDirty() {
        return this.dirty;
    }

    public void save(File file) {
        if (this.isDirty()) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.put("data", this.save(new CompoundTag()));
            compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());

            try {
                NbtIo.writeCompressed(compoundTag, file);
            } catch (IOException iOException) {
                LOGGER.error("Could not save data {}", this, iOException);
            }

            this.setDirty(false);
        }
    }
}

