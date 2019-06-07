package net.minecraft.world;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.datafixers.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.TagHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PersistentStateManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, PersistentState> loadedStates = Maps.newHashMap();
    private final DataFixer dataFixer;
    private final File directory;

    public PersistentStateManager(File file, DataFixer dataFixer) {
        this.dataFixer = dataFixer;
        this.directory = file;
    }

    private File getFile(String string) {
        return new File(this.directory, string + ".dat");
    }

    public <T extends PersistentState> T getOrCreate(Supplier<T> supplier, String string) {
        T persistentState = this.method_20786(supplier, string);
        if (persistentState != null) {
            return persistentState;
        }

        T persistentState2 = (T)supplier.get();
        this.set(persistentState2);
        return persistentState2;
    }

    @Nullable
    public <T extends PersistentState> T method_20786(Supplier<T> supplier, String string) {
        PersistentState persistentState = this.loadedStates.get(string);
        if (persistentState == null && !this.loadedStates.containsKey(string)) {
            persistentState = this.get(supplier, string);
            this.loadedStates.put(string, persistentState);
        }

        return (T)persistentState;
    }

    @Nullable
    private <T extends PersistentState> T get(Supplier<T> supplier, String string) {
        try {
            File file = this.getFile(string);
            if (file.exists()) {
                T persistentState = (T)supplier.get();
                CompoundTag compoundTag = this.method_17923(string, SharedConstants.getGameVersion().getWorldVersion());
                persistentState.fromTag(compoundTag.getCompound("data"));
                return persistentState;
            }
        } catch (Exception exception) {
            LOGGER.error("Error loading saved data: {}", string, exception);
        }

        return null;
    }

    public void set(PersistentState persistentState) {
        this.loadedStates.put(persistentState.getId(), persistentState);
    }

    public CompoundTag method_17923(String string, int i) throws IOException {
        File file = this.getFile(string);

        try (PushbackInputStream pushbackInputStream = new PushbackInputStream(new FileInputStream(file), 2)) {
            CompoundTag compoundTag;
            if (this.method_17921(pushbackInputStream)) {
                compoundTag = NbtIo.readCompressed(pushbackInputStream);
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    compoundTag = NbtIo.read(dataInputStream);
                }
            }

            int j = compoundTag.containsKey("DataVersion", 99) ? compoundTag.getInt("DataVersion") : 1343;
            return TagHelper.update(this.dataFixer, DataFixTypes.field_19219, compoundTag, j, i);
        }
    }

    private boolean method_17921(PushbackInputStream pushbackInputStream) throws IOException {
        byte[] bs = new byte[2];
        boolean bl = false;
        int i = pushbackInputStream.read(bs, 0, 2);
        if (i == 2) {
            int j = (bs[1] & 255) << 8 | bs[0] & 255;
            if (j == 35615) {
                bl = true;
            }
        }

        if (i != 0) {
            pushbackInputStream.unread(bs, 0, i);
        }

        return bl;
    }

    public void save() {
        for (PersistentState persistentState : this.loadedStates.values()) {
            if (persistentState != null) {
                persistentState.method_17919(this.getFile(persistentState.getId()));
            }
        }
    }
}

