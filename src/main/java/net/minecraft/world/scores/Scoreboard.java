package net.minecraft.world.scores;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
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
    private final Map<DisplaySlot, Objective> displayObjectives = new EnumMap(DisplaySlot.class);
    private final Map<String, PlayerTeam> teamsByName = Maps.newHashMap();
    private final Map<String, PlayerTeam> teamsByPlayer = Maps.newHashMap();

    @Nullable
    public Objective getObjective(@Nullable String string) {
        return (Objective)this.objectivesByName.get(string);
    }

    public Objective addObjective(String string, ObjectiveCriteria objectiveCriteria, Component component, ObjectiveCriteria.RenderType renderType) {
        if (this.objectivesByName.containsKey(string)) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        } else {
            Objective objective = new Objective(this, string, objectiveCriteria, component, renderType);
            ((List)this.objectivesByCriteria.computeIfAbsent(objectiveCriteria, (objectiveCriteriax) -> {
                return Lists.newArrayList();
            })).add(objective);
            this.objectivesByName.put(string, objective);
            this.onObjectiveAdded(objective);
            return objective;
        }
    }

    public final void forAllObjectives(ObjectiveCriteria objectiveCriteria, String string, Consumer<Score> consumer) {
        ((List)this.objectivesByCriteria.getOrDefault(objectiveCriteria, Collections.emptyList())).forEach((objective) -> {
            consumer.accept(this.getOrCreatePlayerScore(string, objective));
        });
    }

    public boolean hasPlayerScore(String string, Objective objective) {
        Map<Objective, Score> map = (Map)this.playerScores.get(string);
        if (map == null) {
            return false;
        } else {
            Score score = (Score)map.get(objective);
            return score != null;
        }
    }

    public Score getOrCreatePlayerScore(String string, Objective objective) {
        Map<Objective, Score> map = (Map)this.playerScores.computeIfAbsent(string, (stringx) -> {
            return Maps.newHashMap();
        });
        return (Score)map.computeIfAbsent(objective, (objectivex) -> {
            Score score = new Score(this, objectivex, string);
            score.setScore(0);
            return score;
        });
    }

    public Collection<Score> getPlayerScores(Objective objective) {
        List<Score> list = Lists.newArrayList();
        Iterator var3 = this.playerScores.values().iterator();

        while(var3.hasNext()) {
            Map<Objective, Score> map = (Map)var3.next();
            Score score = (Score)map.get(objective);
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
        return Lists.newArrayList((Iterable)this.playerScores.keySet());
    }

    public void resetPlayerScore(String string, @Nullable Objective objective) {
        Map map2;
        if (objective == null) {
            map2 = (Map)this.playerScores.remove(string);
            if (map2 != null) {
                this.onPlayerRemoved(string);
            }
        } else {
            map2 = (Map)this.playerScores.get(string);
            if (map2 != null) {
                Score score = (Score)map2.remove(objective);
                if (map2.size() < 1) {
                    Map<Objective, Score> map3 = (Map)this.playerScores.remove(string);
                    if (map3 != null) {
                        this.onPlayerRemoved(string);
                    }
                } else if (score != null) {
                    this.onPlayerScoreRemoved(string, objective);
                }
            }
        }

    }

    public Map<Objective, Score> getPlayerScores(String string) {
        Map<Objective, Score> map = (Map)this.playerScores.get(string);
        if (map == null) {
            map = Maps.newHashMap();
        }

        return (Map)map;
    }

    public void removeObjective(Objective objective) {
        this.objectivesByName.remove(objective.getName());
        DisplaySlot[] var2 = DisplaySlot.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            DisplaySlot displaySlot = var2[var4];
            if (this.getDisplayObjective(displaySlot) == objective) {
                this.setDisplayObjective(displaySlot, (Objective)null);
            }
        }

        List<Objective> list = (List)this.objectivesByCriteria.get(objective.getCriteria());
        if (list != null) {
            list.remove(objective);
        }

        Iterator var7 = this.playerScores.values().iterator();

        while(var7.hasNext()) {
            Map<Objective, Score> map = (Map)var7.next();
            map.remove(objective);
        }

        this.onObjectiveRemoved(objective);
    }

    public void setDisplayObjective(DisplaySlot displaySlot, @Nullable Objective objective) {
        this.displayObjectives.put(displaySlot, objective);
    }

    @Nullable
    public Objective getDisplayObjective(DisplaySlot displaySlot) {
        return (Objective)this.displayObjectives.get(displaySlot);
    }

    @Nullable
    public PlayerTeam getPlayerTeam(String string) {
        return (PlayerTeam)this.teamsByName.get(string);
    }

    public PlayerTeam addPlayerTeam(String string) {
        PlayerTeam playerTeam = this.getPlayerTeam(string);
        if (playerTeam != null) {
            LOGGER.warn((String)"Requested creation of existing team '{}'", (Object)string);
            return playerTeam;
        } else {
            playerTeam = new PlayerTeam(this, string);
            this.teamsByName.put(string, playerTeam);
            this.onTeamAdded(playerTeam);
            return playerTeam;
        }
    }

    public void removePlayerTeam(PlayerTeam playerTeam) {
        this.teamsByName.remove(playerTeam.getName());
        Iterator var2 = playerTeam.getPlayers().iterator();

        while(var2.hasNext()) {
            String string = (String)var2.next();
            this.teamsByPlayer.remove(string);
        }

        this.onTeamRemoved(playerTeam);
    }

    public boolean addPlayerToTeam(String string, PlayerTeam playerTeam) {
        if (this.getPlayersTeam(string) != null) {
            this.removePlayerFromTeam(string);
        }

        this.teamsByPlayer.put(string, playerTeam);
        return playerTeam.getPlayers().add(string);
    }

    public boolean removePlayerFromTeam(String string) {
        PlayerTeam playerTeam = this.getPlayersTeam(string);
        if (playerTeam != null) {
            this.removePlayerFromTeam(string, playerTeam);
            return true;
        } else {
            return false;
        }
    }

    public void removePlayerFromTeam(String string, PlayerTeam playerTeam) {
        if (this.getPlayersTeam(string) != playerTeam) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + playerTeam.getName() + "'.");
        } else {
            this.teamsByPlayer.remove(string);
            playerTeam.getPlayers().remove(string);
        }
    }

    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }

    public Collection<PlayerTeam> getPlayerTeams() {
        return this.teamsByName.values();
    }

    @Nullable
    public PlayerTeam getPlayersTeam(String string) {
        return (PlayerTeam)this.teamsByPlayer.get(string);
    }

    public void onObjectiveAdded(Objective objective) {
    }

    public void onObjectiveChanged(Objective objective) {
    }

    public void onObjectiveRemoved(Objective objective) {
    }

    public void onScoreChanged(Score score) {
    }

    public void onPlayerRemoved(String string) {
    }

    public void onPlayerScoreRemoved(String string, Objective objective) {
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
            this.resetPlayerScore(string, (Objective)null);
            this.removePlayerFromTeam(string);
        }
    }

    protected ListTag savePlayerScores() {
        ListTag listTag = new ListTag();
        this.playerScores.values().stream().map(Map::values).forEach((collection) -> {
            collection.forEach((score) -> {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putString("Name", score.getOwner());
                compoundTag.putString("Objective", score.getObjective().getName());
                compoundTag.putInt("Score", score.getScore());
                compoundTag.putBoolean("Locked", score.isLocked());
                listTag.add(compoundTag);
            });
        });
        return listTag;
    }

    protected void loadPlayerScores(ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            String string = compoundTag.getString("Name");
            String string2 = compoundTag.getString("Objective");
            Objective objective = this.getObjective(string2);
            if (objective == null) {
                LOGGER.error((String)"Unknown objective {} for name {}, ignoring", (Object)string2, (Object)string);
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

