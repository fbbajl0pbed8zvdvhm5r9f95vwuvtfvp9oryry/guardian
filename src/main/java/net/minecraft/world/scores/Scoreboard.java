package net.minecraft.world.scores;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.slf4j.Logger;

public class Scoreboard {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<String, Objective> objectivesByName = Maps.newHashMap();
    private final Map<ObjectiveCriteria, List<Objective>> objectivesByCriteria = Maps.newHashMap();
    private final Map<String, Map<Objective, Score>> playerScores = Maps.newHashMap();
    private final Map<DisplaySlot, Objective> displayObjectives = new EnumMap<>(DisplaySlot.class);
    private final Map<String, PlayerTeam> teamsByName = Maps.newHashMap();
    private final Map<String, PlayerTeam> teamsByPlayer = Maps.newHashMap();

    /**
     * Returns a ScoreObjective for the objective name
     */
    @Nullable
    public Objective getObjective(@Nullable String name) {
        return this.objectivesByName.get(name);
    }

    public Objective addObjective(String name, ObjectiveCriteria criteria, Component displayName, ObjectiveCriteria.RenderType renderType) {
        if (this.objectivesByName.containsKey(name)) {
            throw new IllegalArgumentException("An objective with the name '" + name + "' already exists!");
        }

        Objective objective = new Objective(this, name, criteria, displayName, renderType);
        this.objectivesByCriteria.computeIfAbsent(criteria, objectiveCriteria -> Lists.newArrayList()).add(objective);
        this.objectivesByName.put(name, objective);
        this.onObjectiveAdded(objective);
        return objective;
    }

    public final void forAllObjectives(ObjectiveCriteria criteria, String scoreboardName, Consumer<Score> action) {
        this.objectivesByCriteria
            .getOrDefault(criteria, Collections.emptyList())
            .forEach(objective -> action.accept(this.getOrCreatePlayerScore(scoreboardName, objective)));
    }

    /**
     * Returns if the entity has the given ScoreObjective
     */
    public boolean hasPlayerScore(String name, Objective objective) {
        Map<Objective, Score> map = this.playerScores.get(name);
        if (map == null) {
            return false;
        }

        Score score = map.get(objective);
        return score != null;
    }

    /**
     * Get a player's score or create it if it does not exist
     */
    public Score getOrCreatePlayerScore(String username, Objective objective) {
        Map<Objective, Score> map = this.playerScores.computeIfAbsent(username, string -> Maps.newHashMap());
        return map.computeIfAbsent(objective, objectivex -> {
            Score score = new Score(this, objectivex, username);
            score.setScore(0);
            return score;
        });
    }

    /**
     * Returns an array of Score objects, sorting by Score.getScorePoints()
     */
    public Collection<Score> getPlayerScores(Objective objective) {
        List<Score> list = Lists.newArrayList();

        for (Map<Objective, Score> map : this.playerScores.values()) {
            Score score = map.get(objective);
            if (score != null) {
                list.add(score);
            }
        }

        list.sort(Score.SCORE_COMPARATOR);
        return list;
    }

    public Collection<Objective> getObjectives() {
        return this.objectivesByName.values();
    }

    public Collection<String> getObjectiveNames() {
        return this.objectivesByName.keySet();
    }

    public Collection<String> getTrackedPlayers() {
        return Lists.newArrayList(this.playerScores.keySet());
    }

    /**
     * Remove the given ScoreObjective for the given Entity name.
     */
    public void resetPlayerScore(String name, @Nullable Objective objective) {
        if (objective == null) {
            Map<Objective, Score> map = this.playerScores.remove(name);
            if (map != null) {
                this.onPlayerRemoved(name);
            }
        } else {
            Map<Objective, Score> map2 = this.playerScores.get(name);
            if (map2 != null) {
                Score score = map2.remove(objective);
                if (map2.size() < 1) {
                    Map<Objective, Score> map3 = this.playerScores.remove(name);
                    if (map3 != null) {
                        this.onPlayerRemoved(name);
                    }
                } else if (score != null) {
                    this.onPlayerScoreRemoved(name, objective);
                }
            }
        }
    }

    /**
     * Returns all the objectives for the given entity
     */
    public Map<Objective, Score> getPlayerScores(String name) {
        Map<Objective, Score> map = this.playerScores.get(name);
        if (map == null) {
            map = Maps.newHashMap();
        }

        return map;
    }

    public void removeObjective(Objective objective) {
        this.objectivesByName.remove(objective.getName());

        for (DisplaySlot displaySlot : DisplaySlot.values()) {
            if (this.getDisplayObjective(displaySlot) == objective) {
                this.setDisplayObjective(displaySlot, null);
            }
        }

        List<Objective> list = this.objectivesByCriteria.get(objective.getCriteria());
        if (list != null) {
            list.remove(objective);
        }

        for (Map<Objective, Score> map : this.playerScores.values()) {
            map.remove(objective);
        }

        this.onObjectiveRemoved(objective);
    }

    public void setDisplayObjective(DisplaySlot slot, @Nullable Objective objective) {
        this.displayObjectives.put(slot, objective);
    }

    @Nullable
    public Objective getDisplayObjective(DisplaySlot slot) {
        return this.displayObjectives.get(slot);
    }

    /**
     * Retrieve the ScorePlayerTeam instance identified by the passed team name
     */
    @Nullable
    public PlayerTeam getPlayerTeam(String teamName) {
        return this.teamsByName.get(teamName);
    }

    public PlayerTeam addPlayerTeam(String name) {
        PlayerTeam playerTeam = this.getPlayerTeam(name);
        if (playerTeam != null) {
            LOGGER.warn("Requested creation of existing team '{}'", name);
            return playerTeam;
        } else {
            playerTeam = new PlayerTeam(this, name);
            this.teamsByName.put(name, playerTeam);
            this.onTeamAdded(playerTeam);
            return playerTeam;
        }
    }

    /**
     * Removes the team from the scoreboard, updates all player memberships and broadcasts the deletion to all players
     */
    public void removePlayerTeam(PlayerTeam playerTeam) {
        this.teamsByName.remove(playerTeam.getName());

        for (String string : playerTeam.getPlayers()) {
            this.teamsByPlayer.remove(string);
        }

        this.onTeamRemoved(playerTeam);
    }

    public boolean addPlayerToTeam(String playerName, PlayerTeam team) {
        if (this.getPlayersTeam(playerName) != null) {
            this.removePlayerFromTeam(playerName);
        }

        this.teamsByPlayer.put(playerName, team);
        return team.getPlayers().add(playerName);
    }

    public boolean removePlayerFromTeam(String playerName) {
        PlayerTeam playerTeam = this.getPlayersTeam(playerName);
        if (playerTeam != null) {
            this.removePlayerFromTeam(playerName, playerTeam);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Removes the given username from the given ScorePlayerTeam. If the player is not on the team then an IllegalStateException is thrown.
     */
    public void removePlayerFromTeam(String username, PlayerTeam playerTeam) {
        if (this.getPlayersTeam(username) != playerTeam) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + playerTeam.getName() + "'.");
        }

        this.teamsByPlayer.remove(username);
        playerTeam.getPlayers().remove(username);
    }

    /**
     * Retrieve all registered ScorePlayerTeam names
     */
    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }

    /**
     * Retrieve all registered ScorePlayerTeam instances
     */
    public Collection<PlayerTeam> getPlayerTeams() {
        return this.teamsByName.values();
    }

    /**
     * Gets the ScorePlayerTeam object for the given username.
     */
    @Nullable
    public PlayerTeam getPlayersTeam(String username) {
        return this.teamsByPlayer.get(username);
    }

    public void onObjectiveAdded(Objective objective) {
    }

    public void onObjectiveChanged(Objective objective) {
    }

    public void onObjectiveRemoved(Objective objective) {
    }

    public void onScoreChanged(Score score) {
    }

    public void onPlayerRemoved(String scoreName) {
    }

    public void onPlayerScoreRemoved(String scoreName, Objective objective) {
    }

    public void onTeamAdded(PlayerTeam playerTeam) {
    }

    public void onTeamChanged(PlayerTeam playerTeam) {
    }

    public void onTeamRemoved(PlayerTeam playerTeam) {
    }

    public void entityRemoved(Entity entity) {
        if (!(entity instanceof Player) && !entity.isAlive()) {
            String string = entity.getStringUUID();
            this.resetPlayerScore(string, null);
            this.removePlayerFromTeam(string);
        }
    }

    protected ListTag savePlayerScores() {
        ListTag listTag = new ListTag();
        this.playerScores.values().stream().map(Map::values).forEach(collection -> collection.forEach(score -> {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("Name", score.getOwner());
            compoundTag.putString("Objective", score.getObjective().getName());
            compoundTag.putInt("Score", score.getScore());
            compoundTag.putBoolean("Locked", score.isLocked());
            listTag.add(compoundTag);
        }));
        return listTag;
    }

    protected void loadPlayerScores(ListTag tag) {
        for (int i = 0; i < tag.size(); i++) {
            CompoundTag compoundTag = tag.getCompound(i);
            String string = compoundTag.getString("Name");
            String string2 = compoundTag.getString("Objective");
            Objective objective = this.getObjective(string2);
            if (objective == null) {
                LOGGER.error("Unknown objective {} for name {}, ignoring", string2, string);
            } else {
                Score score = this.getOrCreatePlayerScore(string, objective);
                score.setScore(compoundTag.getInt("Score"));
                if (compoundTag.contains("Locked")) {
                    score.setLocked(compoundTag.getBoolean("Locked"));
                }
            }
        }
    }
}

