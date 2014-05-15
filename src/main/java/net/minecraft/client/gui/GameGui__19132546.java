package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
class GameGui__19132546 implements Comparator {
    GameGui__19132546(GameGui var1, Scoreboard var2) {
        this.f_11277913 = var1;
        this.f_22518069 = var2;
    }

    public int compare(PlayerInfo var1, PlayerInfo var2) {
        Team var3 = this.f_22518069.getTeamOfMember(var1.getProfile().getName());
        Team var4 = this.f_22518069.getTeamOfMember(var2.getProfile().getName());
        return ComparisonChain.start()
            .compareFalseFirst(var1.getGameMode() == WorldSettings__GameMode.SPECTATOR, var2.getGameMode() == WorldSettings__GameMode.SPECTATOR)
            .compare(var3 != null ? var3.getName() : "", var4 != null ? var4.getName() : "")
            .compare(var1.getProfile().getName(), var2.getProfile().getName())
            .result();
    }
}

