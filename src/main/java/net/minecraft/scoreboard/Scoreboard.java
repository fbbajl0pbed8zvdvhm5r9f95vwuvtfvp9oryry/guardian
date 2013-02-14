package net.minecraft.scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;

public class Scoreboard {
    private final Map<String, ScoreboardObjective> objectivesByName = new HashMap<>();
    private final Map<ScoreboardCriterion, List<ScoreboardObjective>> objectivesByCriterion = new HashMap<>();
    private final Map<String, Map<ScoreboardObjective, ScoreboardScore>> scores = new HashMap<>();
    private final ScoreboardObjective[] displayObjectives = new ScoreboardObjective[3];
    private final Map<String, Team> teamsByName = new HashMap<>();
    private final Map<String, Team> teamsByMember = new HashMap<>();

    public ScoreboardObjective getObjective(String var1) {
        return this.objectivesByName.get(var1);
    }

    public ScoreboardObjective createObjective(String var1, ScoreboardCriterion var2) {
        ScoreboardObjective var3 = this.getObjective(var1);
        if (var3 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
        }

        var3 = new ScoreboardObjective(this, var1, var2);
        List var4 = this.objectivesByCriterion.get(var2);
        if (var4 == null) {
            var4 = new ArrayList();
            this.objectivesByCriterion.put(var2, var4);
        }

        var4.add(var3);
        this.objectivesByName.put(var1, var3);
        this.onObjectiveCreated(var3);
        return var3;
    }

    public Collection<ScoreboardObjective> getObjectives(ScoreboardCriterion var1) {
        Collection var2 = this.objectivesByCriterion.get(var1);
        return var2 == null ? new ArrayList<>() : new ArrayList<>(var2);
    }

    public ScoreboardScore getScore(String var1, ScoreboardObjective var2) {
        Map var3 = this.scores.get(var1);
        if (var3 == null) {
            var3 = new HashMap();
            this.scores.put(var1, var3);
        }

        ScoreboardScore var4 = (ScoreboardScore)var3.get(var2);
        if (var4 == null) {
            var4 = new ScoreboardScore(this, var2, var1);
            var3.put(var2, var4);
        }

        return var4;
    }

    public Collection<ScoreboardScore> getScores(ScoreboardObjective var1) {
        ArrayList var2 = new ArrayList();

        for (Map var4 : this.scores.values()) {
            ScoreboardScore var5 = (ScoreboardScore)var4.get(var1);
            if (var5 != null) {
                var2.add(var5);
            }
        }

        Collections.sort(var2, ScoreboardScore.COMPARATOR);
        return var2;
    }

    public Collection<ScoreboardObjective> getObjectives() {
        return this.objectivesByName.values();
    }

    public Collection<String> getScoreOwners() {
        return this.scores.keySet();
    }

    public void removeScores(String var1) {
        Map var2 = this.scores.remove(var1);
        if (var2 != null) {
            this.onScoresRemoved(var1);
        }
    }

    public Collection<ScoreboardScore> getScores() {
        Collection var1 = this.scores.values();
        ArrayList var2 = new ArrayList();
        if (var1 != null) {
            for (Map var4 : var1) {
                var2.addAll(var4.values());
            }
        }

        return var2;
    }

    public Map<ScoreboardObjective, ScoreboardScore> getScores(String var1) {
        Map var2 = this.scores.get(var1);
        if (var2 == null) {
            var2 = new HashMap();
        }

        return var2;
    }

    public void removeObjective(ScoreboardObjective var1) {
        this.objectivesByName.remove(var1.getName());

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.getDisplayObjective(var2) == var1) {
                this.setDisplayObjective(var2, null);
            }
        }

        List var5 = this.objectivesByCriterion.get(var1.getCriterion());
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
        return this.teamsByName.get(var1);
    }

    public Team addTeam(String var1) {
        Team var2 = this.getTeam(var1);
        if (var2 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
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

    public void addMemberToTeam(String var1, Team var2) {
        if (this.getTeamOfMember(var1) != null) {
            this.removeMemberFromTeam(var1);
        }

        this.teamsByMember.put(var1, var2);
        var2.getMembers().add(var1);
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

    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }

    public Collection<Team> getTeams() {
        return this.teamsByName.values();
    }

    public Team getTeamOfMember(String var1) {
        return this.teamsByMember.get(var1);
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
                return null;
        }
    }

    public static int getDisplaySlot(String var0) {
        if (var0.equalsIgnoreCase("list")) {
            return 0;
        } else if (var0.equalsIgnoreCase("sidebar")) {
            return 1;
        } else {
            return var0.equalsIgnoreCase("belowName") ? 2 : -1;
        }
    }
}

