package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard extends Scoreboard {
    private final MinecraftServer server;
    private final Set objectives = Sets.newHashSet();
    private ScoreboardState state;

    public ServerScoreboard(MinecraftServer var1) {
        this.server = var1;
    }

    @Override
    public void updateScore(ScoreboardPlayerScore var1) {
        super.updateScore(var1);
        if (this.objectives.contains(var1.getObjective())) {
            this.server.getPlayerManager().sendToAll(new ScoreboardPlayerUpdateS2CPacket(var1));
        }

        this.markDirtyIfNull();
    }

    @Override
    public void updatePlayerScore(String var1) {
        super.updatePlayerScore(var1);
        this.server.getPlayerManager().sendToAll(new ScoreboardPlayerUpdateS2CPacket(var1));
        this.markDirtyIfNull();
    }

    @Override
    public void updatePlayerScore(String var1, ScoreboardObjective var2) {
        super.updatePlayerScore(var1, var2);
        this.server.getPlayerManager().sendToAll(new ScoreboardPlayerUpdateS2CPacket(var1, var2));
        this.markDirtyIfNull();
    }

    @Override
    public void setObjectiveSlot(int var1, ScoreboardObjective var2) {
        ScoreboardObjective var3 = this.getObjectiveForSlot(var1);
        super.setObjectiveSlot(var1, var2);
        if (var3 != var2 && var3 != null) {
            if (this.getSlot(var3) > 0) {
                this.server.getPlayerManager().sendToAll(new ScoreboardDisplayS2CPacket(var1, var2));
            } else {
                this.removeScoreboardObjective(var3);
            }
        }

        if (var2 != null) {
            if (this.objectives.contains(var2)) {
                this.server.getPlayerManager().sendToAll(new ScoreboardDisplayS2CPacket(var1, var2));
            } else {
                this.addScoreboardObjective(var2);
            }
        }

        this.markDirtyIfNull();
    }

    @Override
    public boolean addPlayerToTeam(String var1, String var2) {
        if (super.addPlayerToTeam(var1, var2)) {
            Team var3 = this.getTeam(var2);
            this.server.getPlayerManager().sendToAll(new TeamS2CPacket(var3, Arrays.asList(var1), 3));
            this.markDirtyIfNull();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void removePlayerFromTeam(String var1, Team var2) {
        super.removePlayerFromTeam(var1, var2);
        this.server.getPlayerManager().sendToAll(new TeamS2CPacket(var2, Arrays.asList(var1), 4));
        this.markDirtyIfNull();
    }

    @Override
    public void updateObjective(ScoreboardObjective var1) {
        super.updateObjective(var1);
        this.markDirtyIfNull();
    }

    @Override
    public void updateExistingObjective(ScoreboardObjective var1) {
        super.updateExistingObjective(var1);
        if (this.objectives.contains(var1)) {
            this.server.getPlayerManager().sendToAll(new ScoreboardObjectiveUpdateS2CPacket(var1, 2));
        }

        this.markDirtyIfNull();
    }

    @Override
    public void updateRemovedObjective(ScoreboardObjective var1) {
        super.updateRemovedObjective(var1);
        if (this.objectives.contains(var1)) {
            this.removeScoreboardObjective(var1);
        }

        this.markDirtyIfNull();
    }

    @Override
    public void updateScoreboardTeamAndPlayers(Team var1) {
        super.updateScoreboardTeamAndPlayers(var1);
        this.server.getPlayerManager().sendToAll(new TeamS2CPacket(var1, 0));
        this.markDirtyIfNull();
    }

    @Override
    public void updateScoreboardTeam(Team var1) {
        super.updateScoreboardTeam(var1);
        this.server.getPlayerManager().sendToAll(new TeamS2CPacket(var1, 2));
        this.markDirtyIfNull();
    }

    @Override
    public void updateRemovedTeam(Team var1) {
        super.updateRemovedTeam(var1);
        this.server.getPlayerManager().sendToAll(new TeamS2CPacket(var1, 1));
        this.markDirtyIfNull();
    }

    public void setScoreboardState(ScoreboardState var1) {
        this.state = var1;
    }

    protected void markDirtyIfNull() {
        if (this.state != null) {
            this.state.markDirty();
        }
    }

    public List createChangePackets(ScoreboardObjective var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ScoreboardObjectiveUpdateS2CPacket(var1, 0));

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getObjectiveForSlot(var3) == var1) {
                var2.add(new ScoreboardDisplayS2CPacket(var3, var1));
            }
        }

        for (ScoreboardPlayerScore var4 : this.getAllPlayerScores(var1)) {
            var2.add(new ScoreboardPlayerUpdateS2CPacket(var4));
        }

        return var2;
    }

    public void addScoreboardObjective(ScoreboardObjective var1) {
        List var2 = this.createChangePackets(var1);

        for (ServerPlayerEntity var4 : this.server.getPlayerManager().getPlayers()) {
            for (Packet var6 : var2) {
                var4.networkHandler.sendPacket(var6);
            }
        }

        this.objectives.add(var1);
    }

    public List method_5301(ScoreboardObjective var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ScoreboardObjectiveUpdateS2CPacket(var1, 1));

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getObjectiveForSlot(var3) == var1) {
                var2.add(new ScoreboardDisplayS2CPacket(var3, var1));
            }
        }

        return var2;
    }

    public void removeScoreboardObjective(ScoreboardObjective var1) {
        List var2 = this.method_5301(var1);

        for (ServerPlayerEntity var4 : this.server.getPlayerManager().getPlayers()) {
            for (Packet var6 : var2) {
                var4.networkHandler.sendPacket(var6);
            }
        }

        this.objectives.remove(var1);
    }

    public int getSlot(ScoreboardObjective var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < 19; var3++) {
            if (this.getObjectiveForSlot(var3) == var1) {
                var2++;
            }
        }

        return var2;
    }
}

