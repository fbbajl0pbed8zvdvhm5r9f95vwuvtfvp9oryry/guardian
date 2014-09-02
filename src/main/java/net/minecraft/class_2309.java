package net.minecraft;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
class class_2309 implements Comparator {
    private class_2309() {
    }

    public int compare(PlayerListEntry var1, PlayerListEntry var2) {
        Team var3 = var1.getScoreboardTeam();
        Team var4 = var2.getScoreboardTeam();
        return ComparisonChain.start()
            .compareTrueFirst(var1.getGameMode() != GameMode.SPECTATOR, var2.getGameMode() != GameMode.SPECTATOR)
            .compare(var3 != null ? var3.getName() : "", var4 != null ? var4.getName() : "")
            .compare(var1.getProfile().getName(), var2.getProfile().getName())
            .result();
    }
}

