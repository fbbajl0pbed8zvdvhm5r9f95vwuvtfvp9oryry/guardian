package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.util.Map;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class DimensionDataStorage {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<String, SavedData> cache = Maps.newHashMap();
    private final DataFixer fixerUpper;
    private final HolderLookup.Provider registries;
    private final File dataFolder;

    public DimensionDataStorage(File file, DataFixer dataFixer, HolderLookup.Provider provider) {
        this.fixerUpper = dataFixer;
        this.dataFolder = file;
        this.registries = provider;
    }

    private File getDataFile(String string) {
        return new File(this.dataFolder, string + ".dat");
    }

    public <T extends SavedData> T computeIfAbsent(SavedData.Factory<T> factory, String string) {
        T savedData = this.get(factory, string);
        if (savedData != null) {
            return savedData;
        }

        T savedData2 = (T)factory.constructor().get();
        this.set(string, savedData2);
        return savedData2;
    }

    @Nullable
    public <T extends SavedData> T get(SavedData.Factory<T> factory, String string) {
        SavedData savedData = this.cache.get(string);
        if (savedData == null && !this.cache.containsKey(string)) {
            savedData = this.readSavedData(factory.deserializer(), factory.type(), string);
            this.cache.put(string, savedData);
        }

        return (T)savedData;
    }

    @Nullable
    private <T extends SavedData> T readSavedData(BiFunction<CompoundTag, HolderLookup.Provider, T> biFunction, DataFixTypes dataFixTypes, String string) {
        try {
            File file = this.getDataFile(string);
            if (file.exists()) {
                CompoundTag compoundTag = this.readTagFromDisk(string, dataFixTypes, SharedConstants.getCurrentVersion().getDataVersion().getVersion());
                return biFunction.apply(compoundTag.getCompound("data"), this.registries);
            }
        } catch (Exception exception) {
            LOGGER.error("Error loading saved data: {}", string, exception);
        }

        return null;
    }

    public void set(String string, SavedData savedData) {
        this.cache.put(string, savedData);
    }

    public CompoundTag readTagFromDisk(String string, DataFixTypes dataFixTypes, int i) throws IOException {
        File file = this.getDataFile(string);

        CompoundTag var9;
        try (
            InputStream inputStream = new FileInputStream(file);
            PushbackInputStream pushbackInputStream = new PushbackInputStream(new FastBufferedInputStream(inputStream), 2);
        ) {
            CompoundTag compoundTag;
            if (this.isGzip(pushbackInputStream)) {
                compoundTag = NbtIo.readCompressed(pushbackInputStream, NbtAccounter.unlimitedHeap());
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    compoundTag = NbtIo.read(dataInputStream);
                }
            }

            int j = NbtUtils.getDataVersion(compoundTag, 1343);
            var9 = dataFixTypes.update(this.fixerUpper, compoundTag, j, i);
        }

        return var9;
    }

    private boolean isGzip(PushbackInputStream pushbackInputStream) throws IOException {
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
        this.cache.forEach((string, savedData) -> {
            if (savedData != null) {
                savedData.save(this.getDataFile(string), this.registries);
            }
        });
    }
}

