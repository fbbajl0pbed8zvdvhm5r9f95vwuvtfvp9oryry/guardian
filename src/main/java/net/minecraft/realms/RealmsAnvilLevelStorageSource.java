package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class RealmsAnvilLevelStorageSource {
    private final WorldStorageSource storageSource;

    public RealmsAnvilLevelStorageSource(WorldStorageSource worldStorageSource) {
        this.storageSource = worldStorageSource;
    }
}

