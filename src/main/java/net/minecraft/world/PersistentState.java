package net.minecraft.world;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PersistentState {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String key;
    private boolean dirty;

    public PersistentState(String string) {
        this.key = string;
    }

    public abstract void fromTag(CompoundTag compoundTag);

    public abstract CompoundTag toTag(CompoundTag compoundTag);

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
        return this.key;
    }

    public void method_17919(File file) {
        if (this.isDirty()) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.put("data", this.toTag(new CompoundTag()));
            compoundTag.putInt("DataVersion", SharedConstants.getGameVersion().getWorldVersion());

            try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
                NbtIo.writeCompressed(compoundTag, fileOutputStream);
            } catch (IOException iOException) {
                LOGGER.error("Could not save data {}", this, iOException);
            }

            this.setDirty(false);
        }
    }
}

