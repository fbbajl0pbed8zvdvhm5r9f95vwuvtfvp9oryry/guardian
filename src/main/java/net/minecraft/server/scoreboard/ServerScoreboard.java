package net.minecraft.server.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.scoreboard.SavedScoreboardData;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ServerScoreboard extends Scoreboard {
    private final MinecraftServer server;
    private final Set displayedObjectives = Sets.newHashSet();
    private SavedScoreboardData savedData;

    public ServerScoreboard(MinecraftServer var1) {
        this.server = var1;
    }

    @Override
    public void onScoreUpdated(ScoreboardScore var1) {
        super.onScoreUpdated(var1);
        if (this.displayedObjectives.contains(var1.getObjective())) {
            this.server.getPlayerManager().sendPacket(new ScoreboardScoreS2CPacket(var1, 0));
        }

        this.markDirty();
    }

    @Override
    public void onScoresRemoved(String var1) {
        super.onScoresRemoved(var1);
        this.server.getPlayerManager().sendPacket(new ScoreboardScoreS2CPacket(var1));
        this.markDirty();
    }

    @Override
    public void onScoreRemoved(String var1, ScoreboardObjective var2) {
        super.onScoreRemoved(var1, var2);
        this.server.getPlayerManager().sendPacket(new ScoreboardScoreS2CPacket(var1, var2));
        this.markDirty();
    }

    @Override
    public void setDisplayObjective(int var1, ScoreboardObjective var2) {
        ScoreboardObjective var3 = this.getDisplayObjective(var1);
        super.setDisplayObjective(var1, var2);
        if (var3 != var2 && var3 != null) {
            if (this.getDisplaySlot(var3) > 0) {
                this.server.getPlayerManager().sendPacket(new ScoreboardDisplayS2CPacket(var1, var2));
            } else {
                this.stopDisplayingObjective(var3);
            }
        }

        if (var2 != null) {
            if (this.displayedObjectives.contains(var2)) {
                this.server.getPlayerManager().sendPacket(new ScoreboardDisplayS2CPacket(var1, var2));
            } else {
                this.startDisplayingObjective(var2);
            }
        }

        this.markDirty();
    }

    @Override
    public boolean addMemberToTeam(String var1, String var2) {
        if (super.addMemberToTeam(var1, var2)) {
            Team var3 = this.getTeam(var2);
            this.server.getPlayerManager().sendPacket(new TeamS2CPacket(var3, Arrays.asList(var1), 3));
            this.markDirty();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void removeMemberFromTeam(String var1, Team var2) {
        super.removeMemberFromTeam(var1, var2);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(var2, Arrays.asList(var1), 4));
        this.markDirty();
    }

    @Override
    public void onObjectiveCreated(ScoreboardObjective var1) {
        super.onObjectiveCreated(var1);
        this.markDirty();
    }

    @Override
    public void onObjectiveUpdated(ScoreboardObjective var1) {
        super.onObjectiveUpdated(var1);
        if (this.displayedObjectives.contains(var1)) {
            this.server.getPlayerManager().sendPacket(new ScoreboardObjectiveS2CPacket(var1, 2));
        }

        this.markDirty();
    }

    @Override
    public void onObjectiveRemoved(ScoreboardObjective var1) {
        super.onObjectiveRemoved(var1);
        if (this.displayedObjectives.contains(var1)) {
            this.stopDisplayingObjective(var1);
        }

        this.markDirty();
    }

    @Override
    public void onTeamAdded(Team var1) {
        super.onTeamAdded(var1);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(var1, 0));
        this.markDirty();
    }

    @Override
    public void onTeamUpdated(Team var1) {
        super.onTeamUpdated(var1);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(var1, 2));
        this.markDirty();
    }

    @Override
    public void onTeamRemoved(Team var1) {
        super.onTeamRemoved(var1);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(var1, 1));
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

    public List createStartDisplayingObjectivePackets(ScoreboardObjective var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ScoreboardObjectiveS2CPacket(var1, 0));

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getDisplayObjective(var3) == var1) {
                var2.add(new ScoreboardDisplayS2CPacket(var3, var1));
            }
        }

        for (ScoreboardScore var4 : this.getScores(var1)) {
            var2.add(new ScoreboardScoreS2CPacket(var4, 0));
        }

        return var2;
    }

    public void startDisplayingObjective(ScoreboardObjective var1) {
        List var2 = this.createStartDisplayingObjectivePackets(var1);

        for (ServerPlayerEntity var4 : this.server.getPlayerManager().players) {
            for (Packet var6 : var2) {
                var4.networkHandler.sendPacket(var6);
            }
        }

        this.displayedObjectives.add(var1);
    }

    public List createStopDisplayingObjectivePackets(ScoreboardObjective var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ScoreboardObjectiveS2CPacket(var1, 1));

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getDisplayObjective(var3) == var1) {
                var2.add(new ScoreboardDisplayS2CPacket(var3, var1));
            }
        }

        return var2;
    }

    public void stopDisplayingObjective(ScoreboardObjective var1) {
        List var2 = this.createStopDisplayingObjectivePackets(var1);

        for (ServerPlayerEntity var4 : this.server.getPlayerManager().players) {
            for (Packet var6 : var2) {
                var4.networkHandler.sendPacket(var6);
            }
        }

        this.displayedObjectives.remove(var1);
    }

    public int getDisplaySlot(ScoreboardObjective var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getDisplayObjective(var3) == var1) {
                var2++;
            }
        }

        return var2;
    }
}

