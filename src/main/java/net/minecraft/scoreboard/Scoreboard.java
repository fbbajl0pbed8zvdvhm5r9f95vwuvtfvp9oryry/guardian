package net.minecraft.scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scoreboard {
    private final Map objectives = new HashMap();
    private final Map objectivesByCriterion = new HashMap();
    private final Map playerObjectives = new HashMap();
    private final ScoreboardObjective[] objectivesArray = new ScoreboardObjective[3];
    private final Map teams = new HashMap();
    private final Map teamsByPlayer = new HashMap();

    public ScoreboardObjective getNullableObjective(String var1) {
        return (ScoreboardObjective)this.objectives.get(var1);
    }

    public ScoreboardObjective method_4884(String var1, ScoreboardCriterion var2) {
        ScoreboardObjective var3 = this.getNullableObjective(var1);
        if (var3 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
        }

        var3 = new ScoreboardObjective(this, var1, var2);
        List var4 = (List)this.objectivesByCriterion.get(var2);
        if (var4 == null) {
            var4 = new ArrayList();
            this.objectivesByCriterion.put(var2, var4);
        }

        var4.add(var3);
        this.objectives.put(var1, var3);
        this.updateObjective(var3);
        return var3;
    }

    public Collection getObjective(ScoreboardCriterion var1) {
        Collection var2 = (Collection)this.objectivesByCriterion.get(var1);
        return var2 == null ? new ArrayList() : new ArrayList(var2);
    }

    public ScoreboardPlayerScore getPlayerScore(String var1, ScoreboardObjective var2) {
        Map var3 = (Map)this.playerObjectives.get(var1);
        if (var3 == null) {
            var3 = new HashMap();
            this.playerObjectives.put(var1, var3);
        }

        ScoreboardPlayerScore var4 = (ScoreboardPlayerScore)var3.get(var2);
        if (var4 == null) {
            var4 = new ScoreboardPlayerScore(this, var2, var1);
            var3.put(var2, var4);
        }

        return var4;
    }

    public Collection getAllPlayerScores(ScoreboardObjective var1) {
        ArrayList var2 = new ArrayList();

        for (Map var4 : this.playerObjectives.values()) {
            ScoreboardPlayerScore var5 = (ScoreboardPlayerScore)var4.get(var1);
            if (var5 != null) {
                var2.add(var5);
            }
        }

        Collections.sort(var2, ScoreboardPlayerScore.field_5683);
        return var2;
    }

    public Collection getObjectives() {
        return this.objectives.values();
    }

    public Collection getKnownPlayers() {
        return this.playerObjectives.keySet();
    }

    public void method_4893(String var1) {
        Map var2 = (Map)this.playerObjectives.remove(var1);
        if (var2 != null) {
            this.updatePlayerScore(var1);
        }
    }

    public Collection method_4897() {
        Collection var1 = this.playerObjectives.values();
        ArrayList var2 = new ArrayList();

        for (Map var4 : var1) {
            var2.addAll(var4.values());
        }

        return var2;
    }

    public Map getPlayerObjectives(String var1) {
        Map var2 = (Map)this.playerObjectives.get(var1);
        if (var2 == null) {
            var2 = new HashMap();
        }

        return var2;
    }

    public void removeObjective(ScoreboardObjective var1) {
        this.objectives.remove(var1.getName());

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.getObjectiveForSlot(var2) == var1) {
                this.setObjectiveSlot(var2, null);
            }
        }

        List var5 = (List)this.objectivesByCriterion.get(var1.getCriterion());
        if (var5 != null) {
            var5.remove(var1);
        }

        for (Map var4 : this.playerObjectives.values()) {
            var4.remove(var1);
        }

        this.updateRemovedObjective(var1);
    }

    public void setObjectiveSlot(int var1, ScoreboardObjective var2) {
        this.objectivesArray[var1] = var2;
    }

    public ScoreboardObjective getObjectiveForSlot(int var1) {
        return this.objectivesArray[var1];
    }

    public Team getTeam(String var1) {
        return (Team)this.teams.get(var1);
    }

    public Team addTeam(String var1) {
        Team var2 = this.getTeam(var1);
        if (var2 != null) {
            throw new IllegalArgumentException("A team with the name '" + var1 + "' already exists!");
        }

        var2 = new Team(this, var1);
        this.teams.put(var1, var2);
        this.updateScoreboardTeamAndPlayers(var2);
        return var2;
    }

    public void removeTeam(Team var1) {
        this.teams.remove(var1.getName());

        for (String var3 : var1.getPlayerList()) {
            this.teamsByPlayer.remove(var3);
        }

        this.updateRemovedTeam(var1);
    }

    public boolean addPlayerToTeam(String var1, String var2) {
        if (!this.teams.containsKey(var2)) {
            return false;
        }

        Team var3 = this.getTeam(var2);
        if (this.getPlayerTeam(var1) != null) {
            this.clearPlayerTeam(var1);
        }

        this.teamsByPlayer.put(var1, var3);
        var3.getPlayerList().add(var1);
        return true;
    }

    public boolean clearPlayerTeam(String var1) {
        Team var2 = this.getPlayerTeam(var1);
        if (var2 != null) {
            this.removePlayerFromTeam(var1, var2);
            return true;
        } else {
            return false;
        }
    }

    public void removePlayerFromTeam(String var1, Team var2) {
        if (this.getPlayerTeam(var1) != var2) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + var2.getName() + "'.");
        }

        this.teamsByPlayer.remove(var1);
        var2.getPlayerList().remove(var1);
    }

    public Collection getTeamNames() {
        return this.teams.keySet();
    }

    public Collection getTeams() {
        return this.teams.values();
    }

    public Team getPlayerTeam(String var1) {
        return (Team)this.teamsByPlayer.get(var1);
    }

    public void updateObjective(ScoreboardObjective var1) {
    }

    public void updateExistingObjective(ScoreboardObjective var1) {
    }

    public void updateRemovedObjective(ScoreboardObjective var1) {
    }

    public void updateScore(ScoreboardPlayerScore var1) {
    }

    public void updatePlayerScore(String var1) {
    }

    public void updateScoreboardTeamAndPlayers(Team var1) {
    }

    public void updateScoreboardTeam(Team var1) {
    }

    public void updateRemovedTeam(Team var1) {
    }

    public static String getDisplaySlotName(int var0) {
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

    public static int getDisplaySlotId(String var0) {
        if (var0.equalsIgnoreCase("list")) {
            return 0;
        } else if (var0.equalsIgnoreCase("sidebar")) {
            return 1;
        } else {
            return var0.equalsIgnoreCase("belowName") ? 2 : -1;
        }
    }
}

