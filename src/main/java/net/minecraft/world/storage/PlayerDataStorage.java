package net.minecraft.world.storage;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public interface PlayerDataStorage {
    void savePlayerData(PlayerEntity playerEntity);

    NbtCompound loadPlayerData(PlayerEntity playerEntity);

    String[] getSavedPlayerIds();
}

