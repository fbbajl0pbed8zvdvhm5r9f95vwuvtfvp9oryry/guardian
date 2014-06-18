package net.minecraft.client.gui.overlay;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
class PlayerTabOverlay__PlayerInfoComparator implements Comparator {
    private PlayerTabOverlay__PlayerInfoComparator() {
    }

    public int compare(PlayerInfo var1, PlayerInfo var2) {
        Team var3 = var1.getTeam();
        Team var4 = var2.getTeam();
        return ComparisonChain.start()
            .compareTrueFirst(var1.getGameMode() != WorldSettings__GameMode.SPECTATOR, var2.getGameMode() != WorldSettings__GameMode.SPECTATOR)
            .compare(var3 != null ? var3.getName() : "", var4 != null ? var4.getName() : "")
            .compare(var1.getProfile().getName(), var2.getProfile().getName())
            .result();
    }
}

