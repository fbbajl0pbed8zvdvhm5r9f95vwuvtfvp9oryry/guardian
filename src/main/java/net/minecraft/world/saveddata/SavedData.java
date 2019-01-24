package net.minecraft.world.saveddata;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class SavedData {
    private static final Logger f_06018152 = LogManager.getLogger();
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

    public void m_05088539(File file) {
        if (this.isDirty()) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.put("data", this.writeNbt(new NbtCompound()));
            nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());

            try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
                NbtIo.writeCompressed(nbtCompound, fileOutputStream);
            } catch (IOException iOException) {
                f_06018152.error("Could not save data {}", this, iOException);
            }

            this.setDirty(false);
        }
    }
}

