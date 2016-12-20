package net.minecraft.world.storage;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public interface PlayerDataStorage {
    void savePlayerData(PlayerEntity playerEntity);

    @Nullable
    NbtCompound loadPlayerData(PlayerEntity playerEntity);

    String[] getSavedPlayerIds();
}

