package net.minecraft.server.scoreboard;

import net.minecraft.network.packet.ScoreboardDisplayPacket;
import net.minecraft.network.packet.ScoreboardObjectivePacket;
import net.minecraft.network.packet.ScoreboardScorePacket;
import net.minecraft.scoreboard.SavedScoreboardData;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard extends Scoreboard {
    private final MinecraftServer server;
    private SavedScoreboardData savedData;

    public ServerScoreboard(MinecraftServer var1) {
        this.server = var1;
    }

    @Override
    public void onScoreUpdated(ScoreboardScore var1) {
        super.onScoreUpdated(var1);
        this.server.getPlayerManager().sendPacket(new ScoreboardScorePacket(var1, 0));
        this.markDirty();
    }

    @Override
    public void onScoresRemoved(String var1) {
        super.onScoresRemoved(var1);
        this.server.getPlayerManager().sendPacket(new ScoreboardScorePacket(var1));
        this.markDirty();
    }

    @Override
    public void setDisplayObjective(int var1, ScoreboardObjective var2) {
        super.setDisplayObjective(var1, var2);
        this.server.getPlayerManager().sendPacket(new ScoreboardDisplayPacket(var1, var2));
        this.markDirty();
    }

    @Override
    public void onObjectiveCreated(ScoreboardObjective var1) {
        super.onObjectiveCreated(var1);
        this.server.getPlayerManager().sendPacket(new ScoreboardObjectivePacket(var1, 0));
        this.markDirty();
    }

    @Override
    public void onObjectiveRemoved(ScoreboardObjective var1) {
        super.onObjectiveRemoved(var1);
        this.server.getPlayerManager().sendPacket(new ScoreboardObjectivePacket(var1, 1));
        this.markDirty();
    }

    public void setSavedData(SavedScoreboardData var1) {
        this.savedData = var1;
    }

    protected void markDirty() {
        if (this.savedData != null) {
            this.savedData.markDirty();
        }
    }
}

