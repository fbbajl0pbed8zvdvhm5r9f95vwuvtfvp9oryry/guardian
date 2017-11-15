package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;

public class Scoreboard {
    private final Map<String, ScoreboardObjective> objectivesByName = Maps.newHashMap();
    private final Map<ScoreboardCriterion, List<ScoreboardObjective>> objectivesByCriterion = Maps.newHashMap();
    private final Map<String, Map<ScoreboardObjective, ScoreboardScore>> scores = Maps.newHashMap();
    private final ScoreboardObjective[] displayObjectives = new ScoreboardObjective[19];
    private final Map<String, Team> teamsByName = Maps.newHashMap();
    private final Map<String, Team> teamsByMember = Maps.newHashMap();
    private static String[] displayLocations;

    @Nullable
    public ScoreboardObjective getObjective(String string) {
        return this.objectivesByName.get(string);
    }

    public ScoreboardObjective createObjective(String string, ScoreboardCriterion scoreboardCriterion) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The objective name '" + string + "' is too long!");
        }

        ScoreboardObjective scoreboardObjective = this.getObjective(string);
        if (scoreboardObjective != null) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        }

        scoreboardObjective = new ScoreboardObjective(this, string, scoreboardCriterion);
        List<ScoreboardObjective> list = this.objectivesByCriterion.get(scoreboardCriterion);
        if (list == null) {
            list = Lists.newArrayList();
            this.objectivesByCriterion.put(scoreboardCriterion, list);
        }

        list.add(scoreboardObjective);
        this.objectivesByName.put(string, scoreboardObjective);
        this.onObjectiveCreated(scoreboardObjective);
        return scoreboardObjective;
    }

    public Collection<ScoreboardObjective> getObjectives(ScoreboardCriterion scoreboardCriterion) {
        Collection<ScoreboardObjective> collection = this.objectivesByCriterion.get(scoreboardCriterion);
        return collection == null ? Lists.newArrayList() : Lists.newArrayList(collection);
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

        Map<ScoreboardObjective, ScoreboardScore> map = this.scores.get(string);
        if (map == null) {
            map = Maps.newHashMap();
            this.scores.put(string, map);
        }

        ScoreboardScore scoreboardScore = map.get(scoreboardObjective);
        if (scoreboardScore == null) {
            scoreboardScore = new ScoreboardScore(this, scoreboardObjective, string);
            map.put(scoreboardObjective, scoreboardScore);
        }

        return scoreboardScore;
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
        return this.scores.keySet();
    }

    public void removeScore(String string, ScoreboardObjective scoreboardObjective) {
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

    public Collection<ScoreboardScore> getScores() {
        Collection<Map<ScoreboardObjective, ScoreboardScore>> collection = this.scores.values();
        List<ScoreboardScore> list = Lists.newArrayList();

        for (Map<ScoreboardObjective, ScoreboardScore> map : collection) {
            list.addAll(map.values());
        }

        return list;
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

    public void setDisplayObjective(int i, ScoreboardObjective scoreboardObjective) {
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

    @Environment(EnvType.CLIENT)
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

    public void onObjectiveUpdated(ScoreboardObjective scoreboardObjective) {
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
}

