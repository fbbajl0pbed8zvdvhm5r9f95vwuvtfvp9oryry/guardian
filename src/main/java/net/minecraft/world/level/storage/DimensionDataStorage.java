package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class DimensionDataStorage {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<String, SavedData> cache = Maps.newHashMap();
    private final DataFixer fixerUpper;
    private final File dataFolder;

    public DimensionDataStorage(File dataFolder, DataFixer fixerUpper) {
        this.fixerUpper = fixerUpper;
        this.dataFolder = dataFolder;
    }

    private File getDataFile(String name) {
        return new File(this.dataFolder, name + ".dat");
    }

    public <T extends SavedData> T computeIfAbsent(Function<CompoundTag, T> loadFunction, Supplier<T> createFunction, String name) {
        T savedData = this.get(loadFunction, name);
        if (savedData != null) {
            return savedData;
        }

        T savedData2 = (T)createFunction.get();
        this.set(name, savedData2);
        return savedData2;
    }

    @Nullable
    public <T extends SavedData> T get(Function<CompoundTag, T> loadFunction, String name) {
        SavedData savedData = this.cache.get(name);
        if (savedData == null && !this.cache.containsKey(name)) {
            savedData = this.readSavedData(loadFunction, name);
            this.cache.put(name, savedData);
        }

        return (T)savedData;
    }

    @Nullable
    private <T extends SavedData> T readSavedData(Function<CompoundTag, T> loadFunction, String name) {
        try {
            File file = this.getDataFile(name);
            if (file.exists()) {
                CompoundTag compoundTag = this.readTagFromDisk(name, SharedConstants.getCurrentVersion().getWorldVersion());
                return loadFunction.apply(compoundTag.getCompound("data"));
            }
        } catch (Exception exception) {
            LOGGER.error("Error loading saved data: {}", name, exception);
        }

        return null;
    }

    public void set(String name, SavedData savedData) {
        this.cache.put(name, savedData);
    }

    public CompoundTag readTagFromDisk(String name, int levelVersion) throws IOException {
        File file = this.getDataFile(name);

        try (
            FileInputStream fileInputStream = new FileInputStream(file);
            PushbackInputStream pushbackInputStream = new PushbackInputStream(fileInputStream, 2);
        ) {
            CompoundTag compoundTag;
            if (this.isGzip(pushbackInputStream)) {
                compoundTag = NbtIo.readCompressed(pushbackInputStream);
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    compoundTag = NbtIo.read(dataInputStream);
                }
            }

            int i = compoundTag.contains("DataVersion", 99) ? compoundTag.getInt("DataVersion") : 1343;
            return NbtUtils.update(this.fixerUpper, DataFixTypes.SAVED_DATA, compoundTag, i, levelVersion);
        }
    }

    private boolean isGzip(PushbackInputStream inputStream) throws IOException {
        byte[] bs = new byte[2];
        boolean bl = false;
        int i = inputStream.read(bs, 0, 2);
        if (i == 2) {
            int j = (bs[1] & 255) << 8 | bs[0] & 255;
            if (j == 35615) {
                bl = true;
            }
        }

        if (i != 0) {
            inputStream.unread(bs, 0, i);
        }

        return bl;
    }

    public void save() {
        this.cache.forEach((string, savedData) -> {
            if (savedData != null) {
                savedData.save(this.getDataFile(string));
            }
        });
    }
}

