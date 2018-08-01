package net.minecraft.client.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.DimensionDataStorage;

@Environment(EnvType.CLIENT)
public class ClientSavedDataStorage extends DimensionDataStorage {
    public ClientSavedDataStorage() {
        super(null);
    }

    @Override
    public int getNextCount(DimensionType dimensionType, String string) {
        return 0;
    }
}

