package net.minecraft.world.storage;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.saveddata.SavedData;

public class DimensionDataStorage {
    private final Map<DimensionType, SavedDataStorage> savedDataStorage;
    @Nullable
    private final WorldStorage storage;

    public DimensionDataStorage(@Nullable WorldStorage worldStorage) {
        this.storage = worldStorage;
        Builder<DimensionType, SavedDataStorage> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            SavedDataStorage savedDataStorage = new SavedDataStorage(dimensionType, worldStorage);
            builder.put(dimensionType, savedDataStorage);
            savedDataStorage.loadIdCounts();
        }

        this.savedDataStorage = builder.build();
    }

    @Nullable
    public <T extends SavedData> T load(DimensionType dimensionType, Function<String, T> function, String string) {
        return this.savedDataStorage.get(dimensionType).load(function, string);
    }

    public void set(DimensionType dimensionType, String string, SavedData savedData) {
        this.savedDataStorage.get(dimensionType).set(string, savedData);
    }

    public void save() {
        this.savedDataStorage.values().forEach(SavedDataStorage::save);
    }

    public int getNextCount(DimensionType dimensionType, String string) {
        return this.savedDataStorage.get(dimensionType).getNextCount(string);
    }

    public NbtCompound fixData(String string, int i) throws IOException {
        return SavedDataStorage.fixData(this.storage, DimensionType.OVERWORLD, string, i);
    }
}

