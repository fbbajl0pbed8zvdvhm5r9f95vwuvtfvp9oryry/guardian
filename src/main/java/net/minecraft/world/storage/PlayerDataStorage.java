package net.minecraft.world.storage;

import net.minecraft.entity.mob.player.PlayerEntity;

public interface PlayerDataStorage {
    void savePlayerData(PlayerEntity playerEntity);

    void loadPlayerData(PlayerEntity playerEntity);

    String[] getSavedPlayerIds();
}

