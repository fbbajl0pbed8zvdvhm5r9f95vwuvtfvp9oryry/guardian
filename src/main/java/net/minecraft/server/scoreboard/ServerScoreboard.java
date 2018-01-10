package net.minecraft.server.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ServerScoreboard extends Scoreboard {
    private final MinecraftServer server;
    private final Set<ScoreboardObjective> displayedObjectives = Sets.newHashSet();
    private Runnable[] dirtyListeners = new Runnable[0];

    public ServerScoreboard(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    @Override
    public void onScoreUpdated(ScoreboardScore scoreboardScore) {
        super.onScoreUpdated(scoreboardScore);
        if (this.displayedObjectives.contains(scoreboardScore.getObjective())) {
            this.server
                .getPlayerManager()
                .sendPacket(
                    new ScoreboardScoreS2CPacket(
                        ServerScoreboard.UpdateMode.CHANGE, scoreboardScore.getObjective().getName(), scoreboardScore.getOwner(), scoreboardScore.get()
                    )
                );
        }

        this.markDirty();
    }

    @Override
    public void onScoresRemoved(String string) {
        super.onScoresRemoved(string);
        this.server.getPlayerManager().sendPacket(new ScoreboardScoreS2CPacket(ServerScoreboard.UpdateMode.REMOVE, null, string, 0));
        this.markDirty();
    }

    @Override
    public void onScoreRemoved(String string, ScoreboardObjective scoreboardObjective) {
        super.onScoreRemoved(string, scoreboardObjective);
        if (this.displayedObjectives.contains(scoreboardObjective)) {
            this.server
                .getPlayerManager()
                .sendPacket(new ScoreboardScoreS2CPacket(ServerScoreboard.UpdateMode.REMOVE, scoreboardObjective.getName(), string, 0));
        }

        this.markDirty();
    }

    @Override
    public void setDisplayObjective(int i, @Nullable ScoreboardObjective scoreboardObjective) {
        ScoreboardObjective scoreboardObjective2 = this.getDisplayObjective(i);
        super.setDisplayObjective(i, scoreboardObjective);
        if (scoreboardObjective2 != scoreboardObjective && scoreboardObjective2 != null) {
            if (this.getDisplaySlot(scoreboardObjective2) > 0) {
                this.server.getPlayerManager().sendPacket(new ScoreboardDisplayS2CPacket(i, scoreboardObjective));
            } else {
                this.stopDisplayingObjective(scoreboardObjective2);
            }
        }

        if (scoreboardObjective != null) {
            if (this.displayedObjectives.contains(scoreboardObjective)) {
                this.server.getPlayerManager().sendPacket(new ScoreboardDisplayS2CPacket(i, scoreboardObjective));
            } else {
                this.startDisplayingObjective(scoreboardObjective);
            }
        }

        this.markDirty();
    }

    @Override
    public boolean addMemberToTeam(String string, Team team) {
        if (super.addMemberToTeam(string, team)) {
            this.server.getPlayerManager().sendPacket(new TeamS2CPacket(team, Arrays.asList(string), 3));
            this.markDirty();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void removeMemberFromTeam(String string, Team team) {
        super.removeMemberFromTeam(string, team);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(team, Arrays.asList(string), 4));
        this.markDirty();
    }

    @Override
    public void onObjectiveCreated(ScoreboardObjective scoreboardObjective) {
        super.onObjectiveCreated(scoreboardObjective);
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void onObjectiveChanged(ScoreboardObjective scoreboardObjective) {
        super.onObjectiveChanged(scoreboardObjective);
        if (this.displayedObjectives.contains(scoreboardObjective)) {
            this.server.getPlayerManager().sendPacket(new ScoreboardObjectiveS2CPacket(scoreboardObjective, 2));
        }

        this.markDirty();
    }

    @Override
    public void onObjectiveRemoved(ScoreboardObjective scoreboardObjective) {
        super.onObjectiveRemoved(scoreboardObjective);
        if (this.displayedObjectives.contains(scoreboardObjective)) {
            this.stopDisplayingObjective(scoreboardObjective);
        }

        this.markDirty();
    }

    @Override
    public void onTeamAdded(Team team) {
        super.onTeamAdded(team);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(team, 0));
        this.markDirty();
    }

    @Override
    public void onTeamUpdated(Team team) {
        super.onTeamUpdated(team);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(team, 2));
        this.markDirty();
    }

    @Override
    public void onTeamRemoved(Team team) {
        super.onTeamRemoved(team);
        this.server.getPlayerManager().sendPacket(new TeamS2CPacket(team, 1));
        this.markDirty();
    }

    public void addDirtyListener(Runnable runnable) {
        this.dirtyListeners = Arrays.copyOf(this.dirtyListeners, this.dirtyListeners.length + 1);
        this.dirtyListeners[this.dirtyListeners.length - 1] = runnable;
    }

    protected void markDirty() {
        for (Runnable runnable : this.dirtyListeners) {
            runnable.run();
        }
    }

    public List<Packet<?>> createStartDisplayingObjectivePackets(ScoreboardObjective scoreboardObjective) {
        List<Packet<?>> list = Lists.newArrayList();
        list.add(new ScoreboardObjectiveS2CPacket(scoreboardObjective, 0));

        for (int i = 0; i < 19; i++) {
            if (this.getDisplayObjective(i) == scoreboardObjective) {
                list.add(new ScoreboardDisplayS2CPacket(i, scoreboardObjective));
            }
        }

        for (ScoreboardScore scoreboardScore : this.getScores(scoreboardObjective)) {
            list.add(
                new ScoreboardScoreS2CPacket(
                    ServerScoreboard.UpdateMode.CHANGE, scoreboardScore.getObjective().getName(), scoreboardScore.getOwner(), scoreboardScore.get()
                )
            );
        }

        return list;
    }

    public void startDisplayingObjective(ScoreboardObjective scoreboardObjective) {
        List<Packet<?>> list = this.createStartDisplayingObjectivePackets(scoreboardObjective);

        for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getAll()) {
            for (Packet<?> packet : list) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
            }
        }

        this.displayedObjectives.add(scoreboardObjective);
    }

    public List<Packet<?>> createStopDisplayingObjectivePackets(ScoreboardObjective scoreboardObjective) {
        List<Packet<?>> list = Lists.newArrayList();
        list.add(new ScoreboardObjectiveS2CPacket(scoreboardObjective, 1));

        for (int i = 0; i < 19; i++) {
            if (this.getDisplayObjective(i) == scoreboardObjective) {
                list.add(new ScoreboardDisplayS2CPacket(i, scoreboardObjective));
            }
        }

        return list;
    }

    public void stopDisplayingObjective(ScoreboardObjective scoreboardObjective) {
        List<Packet<?>> list = this.createStopDisplayingObjectivePackets(scoreboardObjective);

        for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getAll()) {
            for (Packet<?> packet : list) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
            }
        }

        this.displayedObjectives.remove(scoreboardObjective);
    }

    public int getDisplaySlot(ScoreboardObjective scoreboardObjective) {
        int i = 0;

        for (int j = 0; j < 19; j++) {
            if (this.getDisplayObjective(j) == scoreboardObjective) {
                i++;
            }
        }

        return i;
    }

    public enum UpdateMode {
        CHANGE,
        REMOVE;
    }
}

