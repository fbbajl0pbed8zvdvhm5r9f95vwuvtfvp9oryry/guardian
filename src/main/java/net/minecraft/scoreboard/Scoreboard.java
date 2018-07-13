package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;

public class Scoreboard {
    private final Map<String, ScoreboardObjective> objectivesByName = Maps.newHashMap();
    private final Map<ScoreboardCriterion, List<ScoreboardObjective>> objectivesByCriterion = Maps.newHashMap();
    private final Map<String, Map<ScoreboardObjective, ScoreboardScore>> scores = Maps.newHashMap();
    private final ScoreboardObjective[] displayObjectives = new ScoreboardObjective[19];
    private final Map<String, Team> teamsByName = Maps.newHashMap();
    private final Map<String, Team> teamsByMember = Maps.newHashMap();
    private static String[] displayLocations;

    @Environment(EnvType.CLIENT)
    public boolean containsObjective(String string) {
        return this.objectivesByName.containsKey(string);
    }

    public ScoreboardObjective getObjectiveByName(String string) {
        return this.objectivesByName.get(string);
    }

    @Nullable
    public ScoreboardObjective getObjective(@Nullable String string) {
        return this.objectivesByName.get(string);
    }

    public ScoreboardObjective createObjective(String string, ScoreboardCriterion scoreboardCriterion, Text text, ScoreboardCriterion.RenderType renderType) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The objective name '" + string + "' is too long!");
        }

        if (this.objectivesByName.containsKey(string)) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        }

        ScoreboardObjective scoreboardObjective = new ScoreboardObjective(this, string, scoreboardCriterion, text, renderType);
        this.objectivesByCriterion.computeIfAbsent(scoreboardCriterion, scoreboardCriterionx -> Lists.newArrayList()).add(scoreboardObjective);
        this.objectivesByName.put(string, scoreboardObjective);
        this.onObjectiveCreated(scoreboardObjective);
        return scoreboardObjective;
    }

    public final void forEachObjective(ScoreboardCriterion scoreboardCriterion, String string, Consumer<ScoreboardScore> consumer) {
        this.objectivesByCriterion
            .getOrDefault(scoreboardCriterion, Collections.emptyList())
            .forEach(scoreboardObjective -> consumer.accept(this.getScore(string, scoreboardObjective)));
    }

    public boolean hasScore(String string, ScoreboardObjective scoreboardObjective) {
        Map<ScoreboardObjective, ScoreboardScore> map = this.scores.get(string);
        if (map == null) {
            return false;
        }

        ScoreboardScore scoreboardScore = map.get(scoreboardObjective);
        return scoreboardScore != null;
    }

    public ScoreboardScore getScore(String string, ScoreboardObjective scoreboardObjective) {
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }

        Map<ScoreboardObjective, ScoreboardScore> map = this.scores.computeIfAbsent(string, stringx -> Maps.newHashMap());
        return map.computeIfAbsent(scoreboardObjective, scoreboardObjectivex -> {
            ScoreboardScore scoreboardScore = new ScoreboardScore(this, scoreboardObjectivex, string);
            scoreboardScore.set(0);
            return scoreboardScore;
        });
    }

    public Collection<ScoreboardScore> getScores(ScoreboardObjective scoreboardObjective) {
        List<ScoreboardScore> list = Lists.newArrayList();

        for (Map<ScoreboardObjective, ScoreboardScore> map : this.scores.values()) {
            ScoreboardScore scoreboardScore = map.get(scoreboardObjective);
            if (scoreboardScore != null) {
                list.add(scoreboardScore);
            }
        }

        Collections.sort(list, ScoreboardScore.COMPARATOR);
        return list;
    }

    public Collection<ScoreboardObjective> getObjectives() {
        return this.objectivesByName.values();
    }

    public Collection<String> getObjectiveNames() {
        return this.objectivesByName.keySet();
    }

    public Collection<String> getScoreOwners() {
        return Lists.newArrayList(this.scores.keySet());
    }

    public void removeScore(String string, @Nullable ScoreboardObjective scoreboardObjective) {
        if (scoreboardObjective == null) {
            Map<ScoreboardObjective, ScoreboardScore> map = this.scores.remove(string);
            if (map != null) {
                this.onScoresRemoved(string);
            }
        } else {
            Map<ScoreboardObjective, ScoreboardScore> map2 = this.scores.get(string);
            if (map2 != null) {
                ScoreboardScore scoreboardScore = map2.remove(scoreboardObjective);
                if (map2.size() < 1) {
                    Map<ScoreboardObjective, ScoreboardScore> map3 = this.scores.remove(string);
                    if (map3 != null) {
                        this.onScoresRemoved(string);
                    }
                } else if (scoreboardScore != null) {
                    this.onScoreRemoved(string, scoreboardObjective);
                }
            }
        }
    }

    public Map<ScoreboardObjective, ScoreboardScore> getScores(String string) {
        Map<ScoreboardObjective, ScoreboardScore> map = this.scores.get(string);
        if (map == null) {
            map = Maps.newHashMap();
        }

        return map;
    }

    public void removeObjective(ScoreboardObjective scoreboardObjective) {
        this.objectivesByName.remove(scoreboardObjective.getName());

        for (int i = 0; i < 19; i++) {
            if (this.getDisplayObjective(i) == scoreboardObjective) {
                this.setDisplayObjective(i, null);
            }
        }

        List<ScoreboardObjective> list = this.objectivesByCriterion.get(scoreboardObjective.getCriterion());
        if (list != null) {
            list.remove(scoreboardObjective);
        }

        for (Map<ScoreboardObjective, ScoreboardScore> map : this.scores.values()) {
            map.remove(scoreboardObjective);
        }

        this.onObjectiveRemoved(scoreboardObjective);
    }

    public void setDisplayObjective(int i, @Nullable ScoreboardObjective scoreboardObjective) {
        this.displayObjectives[i] = scoreboardObjective;
    }

    @Nullable
    public ScoreboardObjective getDisplayObjective(int i) {
        return this.displayObjectives[i];
    }

    public Team getTeam(String string) {
        return this.teamsByName.get(string);
    }

    public Team addTeam(String string) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The team name '" + string + "' is too long!");
        }

        Team team = this.getTeam(string);
        if (team != null) {
            throw new IllegalArgumentException("A team with the name '" + string + "' already exists!");
        }

        team = new Team(this, string);
        this.teamsByName.put(string, team);
        this.onTeamAdded(team);
        return team;
    }

    public void removeTeam(Team team) {
        this.teamsByName.remove(team.getName());

        for (String string : team.getMembers()) {
            this.teamsByMember.remove(string);
        }

        this.onTeamRemoved(team);
    }

    public boolean addMemberToTeam(String string, Team team) {
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }

        if (this.getTeamOfMember(string) != null) {
            this.removeMemberFromTeam(string);
        }

        this.teamsByMember.put(string, team);
        return team.getMembers().add(string);
    }

    public boolean removeMemberFromTeam(String string) {
        Team team = this.getTeamOfMember(string);
        if (team != null) {
            this.removeMemberFromTeam(string, team);
            return true;
        } else {
            return false;
        }
    }

    public void removeMemberFromTeam(String string, Team team) {
        if (this.getTeamOfMember(string) != team) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + team.getName() + "'.");
        }

        this.teamsByMember.remove(string);
        team.getMembers().remove(string);
    }

    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }

    public Collection<Team> getTeams() {
        return this.teamsByName.values();
    }

    @Nullable
    public Team getTeamOfMember(String string) {
        return this.teamsByMember.get(string);
    }

    public void onObjectiveCreated(ScoreboardObjective scoreboardObjective) {
    }

    public void onObjectiveChanged(ScoreboardObjective scoreboardObjective) {
    }

    public void onObjectiveRemoved(ScoreboardObjective scoreboardObjective) {
    }

    public void onScoreUpdated(ScoreboardScore scoreboardScore) {
    }

    public void onScoresRemoved(String string) {
    }

    public void onScoreRemoved(String string, ScoreboardObjective scoreboardObjective) {
    }

    public void onTeamAdded(Team team) {
    }

    public void onTeamUpdated(Team team) {
    }

    public void onTeamRemoved(Team team) {
    }

    public static String getDisplayLocation(int i) {
        switch (i) {
            case 0:
                return "list";
            case 1:
                return "sidebar";
            case 2:
                return "belowName";
            default:
                if (i >= 3 && i <= 18) {
                    Formatting formatting = Formatting.byId(i - 3);
                    if (formatting != null && formatting != Formatting.RESET) {
                        return "sidebar.team." + formatting.getName();
                    }
                }

                return null;
        }
    }

    public static int getDisplaySlot(String string) {
        if ("list".equalsIgnoreCase(string)) {
            return 0;
        }

        if ("sidebar".equalsIgnoreCase(string)) {
            return 1;
        }

        if ("belowName".equalsIgnoreCase(string)) {
            return 2;
        }

        if (string.startsWith("sidebar.team.")) {
            String string2 = string.substring("sidebar.team.".length());
            Formatting formatting = Formatting.byName(string2);
            if (formatting != null && formatting.getId() >= 0) {
                return formatting.getId() + 3;
            }
        }

        return -1;
    }

    public static String[] getDisplayLocations() {
        if (displayLocations == null) {
            displayLocations = new String[19];

            for (int i = 0; i < 19; i++) {
                displayLocations[i] = getDisplayLocation(i);
            }
        }

        return displayLocations;
    }

    public void onEntityRemoved(Entity entity) {
        if (entity != null && !(entity instanceof PlayerEntity) && !entity.isAlive()) {
            String string = entity.getUuidString();
            this.removeScore(string, null);
            this.removeMemberFromTeam(string);
        }
    }

    protected NbtList scoresToNbt() {
        NbtList nbtList = new NbtList();
        this.scores
            .values()
            .stream()
            .map(Map::values)
            .forEach(collection -> collection.stream().filter(scoreboardScore -> scoreboardScore.getObjective() != null).forEach(scoreboardScore -> {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("Name", scoreboardScore.getOwner());
                nbtCompound.putString("Objective", scoreboardScore.getObjective().getName());
                nbtCompound.putInt("Score", scoreboardScore.get());
                nbtCompound.putBoolean("Locked", scoreboardScore.isLocked());
                nbtList.add(nbtCompound);
            }));
        return nbtList;
    }

    protected void scoresFromNbt(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            ScoreboardObjective scoreboardObjective = this.getObjectiveByName(nbtCompound.getString("Objective"));
            String string = nbtCompound.getString("Name");
            if (string.length() > 40) {
                string = string.substring(0, 40);
            }

            ScoreboardScore scoreboardScore = this.getScore(string, scoreboardObjective);
            scoreboardScore.set(nbtCompound.getInt("Score"));
            if (nbtCompound.contains("Locked")) {
                scoreboardScore.setLocked(nbtCompound.getBoolean("Locked"));
            }
        }
    }
}

