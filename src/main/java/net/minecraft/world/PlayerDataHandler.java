package net.minecraft.world;

import net.minecraft.entity.player.PlayerEntity;

public interface PlayerDataHandler {
    void savePlayerData(PlayerEntity player);

    void loadPlayerData(PlayerEntity player);

    String[] getSavedPlayerIds();
}

