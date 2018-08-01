package net.minecraft.world;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.DimensionDataStorage;

public interface SavedDataAccess {
    @Nullable
    DimensionDataStorage getDimensionDataStorage();

    @Nullable
    default <T extends SavedData> T loadSavedData(DimensionType dimensionType, Function<String, T> function, String string) {
        DimensionDataStorage dimensionDataStorage = this.getDimensionDataStorage();
        return dimensionDataStorage == null ? null : dimensionDataStorage.load(dimensionType, function, string);
    }

    default void setSavedData(DimensionType dimensionType, String string, SavedData savedData) {
        DimensionDataStorage dimensionDataStorage = this.getDimensionDataStorage();
        if (dimensionDataStorage != null) {
            dimensionDataStorage.set(dimensionType, string, savedData);
        }
    }

    default int getSavedDataCount(DimensionType dimensionType, String string) {
        return this.getDimensionDataStorage().getNextCount(dimensionType, string);
    }
}

