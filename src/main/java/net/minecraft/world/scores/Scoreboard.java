package net.minecraft.world.scores;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Scoreboard {
    public static final int DISPLAY_SLOT_LIST = 0;
    public static final int DISPLAY_SLOT_SIDEBAR = 1;
    public static final int DISPLAY_SLOT_BELOW_NAME = 2;
    public static final int DISPLAY_SLOT_TEAMS_SIDEBAR_START = 3;
    public static final int DISPLAY_SLOT_TEAMS_SIDEBAR_END = 18;
    public static final int DISPLAY_SLOTS = 19;
    public static final int MAX_NAME_LENGTH = 40;
    private final Map<String, Objective> objectivesByName = Maps.newHashMap();
    private final Map<ObjectiveCriteria, List<Objective>> objectivesByCriteria = Maps.newHashMap();
    private final Map<String, Map<Objective, Score>> playerScores = Maps.newHashMap();
    private final Objective[] displayObjectives = new Objective[19];
    private final Map<String, PlayerTeam> teamsByName = Maps.newHashMap();
    private final Map<String, PlayerTeam> teamsByPlayer = Maps.newHashMap();
    private static String[] displaySlotNames;

    public boolean hasObjective(String string) {
        return this.objectivesByName.containsKey(string);
    }

    public Objective getOrCreateObjective(String string) {
        return this.objectivesByName.get(string);
    }

    /**
     * Returns a ScoreObjective for the objective name
     */
    @Nullable
    public Objective getObjective(@Nullable String name) {
        return this.objectivesByName.get(name);
    }

    public Objective addObjective(String string, ObjectiveCriteria objectiveCriteria, Component component, ObjectiveCriteria.RenderType renderType) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The objective name '" + string + "' is too long!");
        }

        if (this.objectivesByName.containsKey(string)) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        }

        Objective objective = new Objective(this, string, objectiveCriteria, component, renderType);
        this.objectivesByCriteria.computeIfAbsent(objectiveCriteria, objectiveCriteriax -> Lists.newArrayList()).add(objective);
        this.objectivesByName.put(string, objective);
        this.onObjectiveAdded(objective);
        return objective;
    }

    public final void forAllObjectives(ObjectiveCriteria objectiveCriteria, String string, Consumer<Score> consumer) {
        this.objectivesByCriteria
            .getOrDefault(objectiveCriteria, Collections.emptyList())
            .forEach(objective -> consumer.accept(this.getOrCreatePlayerScore(string, objective)));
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
        if (username.length() > 40) {
            throw new IllegalArgumentException("The player name '" + username + "' is too long!");
        }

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

        for (int i = 0; i < 19; i++) {
            if (this.getDisplayObjective(i) == objective) {
                this.setDisplayObjective(i, null);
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

    /**
     * 0 is tab menu, 1 is sidebar, 2 is below name
     */
    public void setDisplayObjective(int objectiveSlot, @Nullable Objective objective) {
        this.displayObjectives[objectiveSlot] = objective;
    }

    /**
     * 0 is tab menu, 1 is sidebar, 2 is below name
     */
    @Nullable
    public Objective getDisplayObjective(int slot) {
        return this.displayObjectives[slot];
    }

    /**
     * Retrieve the ScorePlayerTeam instance identified by the passed team name
     */
    @Nullable
    public PlayerTeam getPlayerTeam(String teamName) {
        return this.teamsByName.get(teamName);
    }

    public PlayerTeam addPlayerTeam(String name) {
        if (name.length() > 16) {
            throw new IllegalArgumentException("The team name '" + name + "' is too long!");
        }

        PlayerTeam playerTeam = this.getPlayerTeam(name);
        if (playerTeam != null) {
            throw new IllegalArgumentException("A team with the name '" + name + "' already exists!");
        }

        playerTeam = new PlayerTeam(this, name);
        this.teamsByName.put(name, playerTeam);
        this.onTeamAdded(playerTeam);
        return playerTeam;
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

    public boolean addPlayerToTeam(String string, PlayerTeam playerTeam) {
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }

        if (this.getPlayersTeam(string) != null) {
            this.removePlayerFromTeam(string);
        }

        this.teamsByPlayer.put(string, playerTeam);
        return playerTeam.getPlayers().add(string);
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

    /**
     * Returns 'list' for 0, 'sidebar' for 1, 'belowName for 2, otherwise null.
     */
    public static String getDisplaySlotName(int id) {
        switch (id) {
            case 0:
                return "list";
            case 1:
                return "sidebar";
            case 2:
                return "belowName";
            default:
                if (id >= 3 && id <= 18) {
                    ChatFormatting chatFormatting = ChatFormatting.getById(id - 3);
                    if (chatFormatting != null && chatFormatting != ChatFormatting.RESET) {
                        return "sidebar.team." + chatFormatting.getName();
                    }
                }

                return null;
        }
    }

    /**
     * Returns 0 for (case-insensitive) 'list', 1 for 'sidebar', 2 for 'belowName', otherwise -1.
     */
    public static int getDisplaySlotByName(String name) {
        if ("list".equalsIgnoreCase(name)) {
            return 0;
        }

        if ("sidebar".equalsIgnoreCase(name)) {
            return 1;
        }

        if ("belowName".equalsIgnoreCase(name)) {
            return 2;
        }

        if (name.startsWith("sidebar.team.")) {
            String string = name.substring("sidebar.team.".length());
            ChatFormatting chatFormatting = ChatFormatting.getByName(string);
            if (chatFormatting != null && chatFormatting.getId() >= 0) {
                return chatFormatting.getId() + 3;
            }
        }

        return -1;
    }

    public static String[] getDisplaySlotNames() {
        if (displaySlotNames == null) {
            displaySlotNames = new String[19];

            for (int i = 0; i < 19; i++) {
                displaySlotNames[i] = getDisplaySlotName(i);
            }
        }

        return displaySlotNames;
    }

    public void entityRemoved(Entity entity) {
        if (entity != null && !(entity instanceof Player) && !entity.isAlive()) {
            String string = entity.getStringUUID();
            this.resetPlayerScore(string, null);
            this.removePlayerFromTeam(string);
        }
    }

    protected ListTag savePlayerScores() {
        ListTag listTag = new ListTag();
        this.playerScores
            .values()
            .stream()
            .map(Map::values)
            .forEach(collection -> collection.stream().filter(score -> score.getObjective() != null).forEach(score -> {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putString("Name", score.getOwner());
                compoundTag.putString("Objective", score.getObjective().getName());
                compoundTag.putInt("Score", score.getScore());
                compoundTag.putBoolean("Locked", score.isLocked());
                listTag.add(compoundTag);
            }));
        return listTag;
    }

    protected void loadPlayerScores(ListTag listTag) {
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
            Objective objective = this.getOrCreateObjective(compoundTag.getString("Objective"));
            String string = compoundTag.getString("Name");
            if (string.length() > 40) {
                string = string.substring(0, 40);
            }

            Score score = this.getOrCreatePlayerScore(string, objective);
            score.setScore(compoundTag.getInt("Score"));
            if (compoundTag.contains("Locked")) {
                score.setLocked(compoundTag.getBoolean("Locked"));
            }
        }
    }
}

