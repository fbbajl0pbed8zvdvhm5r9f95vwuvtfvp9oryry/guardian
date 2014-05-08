package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
class GameGui__19132546 implements Comparator {
    GameGui__19132546(GameGui var1) {
        this.f_11277913 = var1;
    }

    public int compare(PlayerInfo var1, PlayerInfo var2) {
        return ComparisonChain.start()
            .compareFalseFirst(var1.getGameMode() == WorldSettings__GameMode.SPECTATOR, var2.getGameMode() == WorldSettings__GameMode.SPECTATOR)
            .result();
    }
}

