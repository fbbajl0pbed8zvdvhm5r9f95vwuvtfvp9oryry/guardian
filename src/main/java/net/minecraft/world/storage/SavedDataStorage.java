package net.minecraft.world.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixTypes;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DimensionType dimension;
    private final Map<String, SavedData> savedDataById = Maps.newHashMap();
    private final Object2IntMap<String> idCounts = new Object2IntOpenHashMap<>();
    @Nullable
    private final WorldStorage storage;

    public SavedDataStorage(DimensionType dimensionType, @Nullable WorldStorage worldStorage) {
        this.dimension = dimensionType;
        this.storage = worldStorage;
        this.idCounts.defaultReturnValue(-1);
    }

    @Nullable
    public <T extends SavedData> T load(Function<String, T> function, String string) {
        SavedData savedData = this.savedDataById.get(string);
        if (savedData == null && this.storage != null) {
            try {
                File file = this.storage.getDataFile(this.dimension, string);
                if (file != null && file.exists()) {
                    savedData = function.apply(string);
                    savedData.readNbt(fixData(this.storage, this.dimension, string, SharedConstants.m_66841122().getWorldVersion()).getCompound("data"));
                    this.savedDataById.put(string, savedData);
                }
            } catch (Exception exception) {
                LOGGER.error("Error loading saved data: {}", string, exception);
            }
        }

        return (T)savedData;
    }

    public void set(String string, SavedData savedData) {
        this.savedDataById.put(string, savedData);
    }

    public void loadIdCounts() {
        try {
            this.idCounts.clear();
            if (this.storage == null) {
                return;
            }

            File file = this.storage.getDataFile(this.dimension, "idcounts");
            if (file != null && file.exists()) {
                DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
                NbtCompound nbtCompound = NbtIo.read(dataInputStream);
                dataInputStream.close();

                for (String string : nbtCompound.getKeys()) {
                    if (nbtCompound.contains(string, 99)) {
                        this.idCounts.put(string, nbtCompound.getInt(string));
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Could not load aux values", exception);
        }
    }

    public int getNextCount(String string) {
        int i = this.idCounts.getInt(string) + 1;
        this.idCounts.put(string, i);
        if (this.storage == null) {
            return i;
        }

        try {
            File file = this.storage.getDataFile(this.dimension, "idcounts");
            if (file != null) {
                NbtCompound nbtCompound = new NbtCompound();

                for (Entry<String> entry : this.idCounts.object2IntEntrySet()) {
                    nbtCompound.putInt(entry.getKey(), entry.getIntValue());
                }

                DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
                NbtIo.write(nbtCompound, dataOutputStream);
                dataOutputStream.close();
            }
        } catch (Exception exception) {
            LOGGER.error("Could not get free aux value {}", string, exception);
        }

        return i;
    }

    public static NbtCompound fixData(WorldStorage worldStorage, DimensionType dimensionType, String string, int i) throws IOException {
        File file = worldStorage.getDataFile(dimensionType, string);

        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            NbtCompound nbtCompound = NbtIo.readCompressed(fileInputStream);
            int j = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : 1343;
            return NbtUtils.fix(worldStorage.getDataFixer(), DataFixTypes.SAVED_DATA, nbtCompound, j, i);
        }
    }

    public void save() {
        if (this.storage != null) {
            for (SavedData savedData : this.savedDataById.values()) {
                if (savedData.isDirty()) {
                    this.save(savedData);
                    savedData.setDirty(false);
                }
            }
        }
    }

    private void save(SavedData savedData) {
        if (this.storage != null) {
            try {
                File file = this.storage.getDataFile(this.dimension, savedData.getId());
                if (file != null) {
                    NbtCompound nbtCompound = new NbtCompound();
                    nbtCompound.put("data", savedData.writeNbt(new NbtCompound()));
                    nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    NbtIo.writeCompressed(nbtCompound, fileOutputStream);
                    fileOutputStream.close();
                }
            } catch (Exception exception) {
                LOGGER.error("Could not save data {}", savedData, exception);
            }
        }
    }
}

