package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;

public class Scoreboard {
    private final Map objectivesByName = Maps.newHashMap();
    private final Map objectivesByCriterion = Maps.newHashMap();
    private final Map scores = Maps.newHashMap();
    private final ScoreboardObjective[] displayObjectives = new ScoreboardObjective[19];
    private final Map teamsByName = Maps.newHashMap();
    private final Map teamsByMember = Maps.newHashMap();
    private static String[] displayLocations = null;

    public ScoreboardObjective getObjective(String var1) {
        return (ScoreboardObjective)this.objectivesByName.get(var1);
    }

    public ScoreboardObjective createObjective(String var1, ScoreboardCriterion var2) {
        ScoreboardObjective var3 = this.getObjective(var1);
        if (var3 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
        }

        var3 = new ScoreboardObjective(this, var1, var2);
        List var4 = (List)this.objectivesByCriterion.get(var2);
        if (var4 == null) {
            var4 = Lists.newArrayList();
            this.objectivesByCriterion.put(var2, var4);
        }

        var4.add(var3);
        this.objectivesByName.put(var1, var3);
        this.onObjectiveCreated(var3);
        return var3;
    }

    public Collection getObjectives(ScoreboardCriterion var1) {
        Collection var2 = (Collection)this.objectivesByCriterion.get(var1);
        return var2 == null ? Lists.newArrayList() : Lists.newArrayList(var2);
    }

    public boolean hasScore(String var1, ScoreboardObjective var2) {
        Map var3 = (Map)this.scores.get(var1);
        if (var3 == null) {
            return false;
        }

        ScoreboardScore var4 = (ScoreboardScore)var3.get(var2);
        return var4 != null;
    }

    public ScoreboardScore getScore(String var1, ScoreboardObjective var2) {
        Map var3 = (Map)this.scores.get(var1);
        if (var3 == null) {
            var3 = Maps.newHashMap();
            this.scores.put(var1, var3);
        }

        ScoreboardScore var4 = (ScoreboardScore)var3.get(var2);
        if (var4 == null) {
            var4 = new ScoreboardScore(this, var2, var1);
            var3.put(var2, var4);
        }

        return var4;
    }

    public Collection getScores(ScoreboardObjective var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Map var4 : this.scores.values()) {
            ScoreboardScore var5 = (ScoreboardScore)var4.get(var1);
            if (var5 != null) {
                var2.add(var5);
            }
        }

        Collections.sort(var2, ScoreboardScore.COMPARATOR);
        return var2;
    }

    public Collection getObjectives() {
        return this.objectivesByName.values();
    }

    public Collection getScoreOwners() {
        return this.scores.keySet();
    }

    public void removeScore(String var1, ScoreboardObjective var2) {
        if (var2 == null) {
            Map var3 = (Map)this.scores.remove(var1);
            if (var3 != null) {
                this.onScoresRemoved(var1);
            }
        } else {
            Map var6 = (Map)this.scores.get(var1);
            if (var6 != null) {
                ScoreboardScore var4 = (ScoreboardScore)var6.remove(var2);
                if (var6.size() < 1) {
                    Map var5 = (Map)this.scores.remove(var1);
                    if (var5 != null) {
                        this.onScoresRemoved(var1);
                    }
                } else if (var4 != null) {
                    this.onScoreRemoved(var1, var2);
                }
            }
        }
    }

    public Collection getScores() {
        Collection var1 = this.scores.values();
        ArrayList var2 = Lists.newArrayList();

        for (Map var4 : var1) {
            var2.addAll(var4.values());
        }

        return var2;
    }

    public Map getScores(String var1) {
        Map var2 = (Map)this.scores.get(var1);
        if (var2 == null) {
            var2 = Maps.newHashMap();
        }

        return var2;
    }

    public void removeObjective(ScoreboardObjective var1) {
        this.objectivesByName.remove(var1.getName());

        for (int var2 = 0; var2 < 19; var2++) {
            if (this.getDisplayObjective(var2) == var1) {
                this.setDisplayObjective(var2, null);
            }
        }

        List var5 = (List)this.objectivesByCriterion.get(var1.getCriterion());
        if (var5 != null) {
            var5.remove(var1);
        }

        for (Map var4 : this.scores.values()) {
            var4.remove(var1);
        }

        this.onObjectiveRemoved(var1);
    }

    public void setDisplayObjective(int var1, ScoreboardObjective var2) {
        this.displayObjectives[var1] = var2;
    }

    public ScoreboardObjective getDisplayObjective(int var1) {
        return this.displayObjectives[var1];
    }

    public Team getTeam(String var1) {
        return (Team)this.teamsByName.get(var1);
    }

    public Team addTeam(String var1) {
        Team var2 = this.getTeam(var1);
        if (var2 != null) {
            throw new IllegalArgumentException("A team with the name '" + var1 + "' already exists!");
        }

        var2 = new Team(this, var1);
        this.teamsByName.put(var1, var2);
        this.onTeamAdded(var2);
        return var2;
    }

    public void removeTeam(Team var1) {
        this.teamsByName.remove(var1.getName());

        for (String var3 : var1.getMembers()) {
            this.teamsByMember.remove(var3);
        }

        this.onTeamRemoved(var1);
    }

    public boolean addMemberToTeam(String var1, String var2) {
        if (!this.teamsByName.containsKey(var2)) {
            return false;
        }

        Team var3 = this.getTeam(var2);
        if (this.getTeamOfMember(var1) != null) {
            this.removeMemberFromTeam(var1);
        }

        this.teamsByMember.put(var1, var3);
        var3.getMembers().add(var1);
        return true;
    }

    public boolean removeMemberFromTeam(String var1) {
        Team var2 = this.getTeamOfMember(var1);
        if (var2 != null) {
            this.removeMemberFromTeam(var1, var2);
            return true;
        } else {
            return false;
        }
    }

    public void removeMemberFromTeam(String var1, Team var2) {
        if (this.getTeamOfMember(var1) != var2) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + var2.getName() + "'.");
        }

        this.teamsByMember.remove(var1);
        var2.getMembers().remove(var1);
    }

    public Collection getTeamNames() {
        return this.teamsByName.keySet();
    }

    public Collection getTeams() {
        return this.teamsByName.values();
    }

    public Team getTeamOfMember(String var1) {
        return (Team)this.teamsByMember.get(var1);
    }

    public void onObjectiveCreated(ScoreboardObjective var1) {
    }

    public void onObjectiveUpdated(ScoreboardObjective var1) {
    }

    public void onObjectiveRemoved(ScoreboardObjective var1) {
    }

    public void onScoreUpdated(ScoreboardScore var1) {
    }

    public void onScoresRemoved(String var1) {
    }

    public void onScoreRemoved(String var1, ScoreboardObjective var2) {
    }

    public void onTeamAdded(Team var1) {
    }

    public void onTeamUpdated(Team var1) {
    }

    public void onTeamRemoved(Team var1) {
    }

    public static String getDisplayLocation(int var0) {
        switch (var0) {
            case 0:
                return "list";
            case 1:
                return "sidebar";
            case 2:
                return "belowName";
            default:
                if (var0 >= 3 && var0 <= 18) {
                    Formatting var1 = Formatting.byId(var0 - 3);
                    if (var1 != null && var1 != Formatting.RESET) {
                        return "sidebar.team." + var1.getName();
                    }
                }

                return null;
        }
    }

    public static int getDisplaySlot(String var0) {
        if (var0.equalsIgnoreCase("list")) {
            return 0;
        }

        if (var0.equalsIgnoreCase("sidebar")) {
            return 1;
        }

        if (var0.equalsIgnoreCase("belowName")) {
            return 2;
        }

        if (var0.startsWith("sidebar.team.")) {
            String var1 = var0.substring("sidebar.team.".length());
            Formatting var2 = Formatting.byName(var1);
            if (var2 != null && var2.getId() >= 0) {
                return var2.getId() + 3;
            }
        }

        return -1;
    }

    public static String[] getDisplayLocations() {
        if (displayLocations == null) {
            displayLocations = new String[19];

            for (int var0 = 0; var0 < 19; var0++) {
                displayLocations[var0] = getDisplayLocation(var0);
            }
        }

        return displayLocations;
    }

    public void onEntityRemoved(Entity var1) {
        if (var1 != null && !(var1 instanceof PlayerEntity) && !var1.isAlive()) {
            String var2 = var1.getUuid().toString();
            this.removeScore(var2, null);
            this.removeMemberFromTeam(var2);
        }
    }
}

