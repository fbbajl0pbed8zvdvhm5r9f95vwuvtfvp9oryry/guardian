package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public class ScoreboardState extends PersistentState {
    private Scoreboard scoreboard;
    private NbtCompound nbt;

    public ScoreboardState() {
        this("scoreboard");
    }

    public ScoreboardState(String var1) {
        super(var1);
    }

    public void setScoreboard(Scoreboard var1) {
        this.scoreboard = var1;
        if (this.nbt != null) {
            this.fromNbt(this.nbt);
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            this.nbt = var1;
        } else {
            this.method_4912(var1.getList("Objectives"));
            this.method_4914(var1.getList("PlayerScores"));
            if (var1.contains("DisplaySlots")) {
                this.deserializeDisplaySlots(var1.getCompound("DisplaySlots"));
            }

            if (var1.contains("Teams")) {
                this.deserializeTeams(var1.getList("Teams"));
            }
        }
    }

    protected void deserializeTeams(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = (NbtCompound)var1.getItem(var2);
            Team var4 = this.scoreboard.addTeam(var3.getString("Name"));
            var4.setDisplayName(var3.getString("DisplayName"));
            var4.setPrefix(var3.getString("Prefix"));
            var4.setSuffix(var3.getString("Suffix"));
            if (var3.contains("AllowFriendlyFire")) {
                var4.setFriendlyFireAllowed(var3.getBoolean("AllowFriendlyFire"));
            }

            if (var3.contains("SeeFriendlyInvisibles")) {
                var4.setShowFriendlyInvisibles(var3.getBoolean("SeeFriendlyInvisibles"));
            }

            this.deserializeTeamPlayers(var4, var3.getList("Players"));
        }
    }

    protected void deserializeTeamPlayers(Team var1, NbtList var2) {
        for (int var3 = 0; var3 < var2.size(); var3++) {
            this.scoreboard.method_4883(((NbtString)var2.getItem(var3)).value, var1);
        }
    }

    protected void deserializeDisplaySlots(NbtCompound var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            if (var1.contains("slot_" + var2)) {
                String var3 = var1.getString("slot_" + var2);
                ScoreboardObjective var4 = this.scoreboard.getNullableObjective(var3);
                this.scoreboard.setObjectiveSlot(var2, var4);
            }
        }
    }

    protected void method_4912(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = (NbtCompound)var1.getItem(var2);
            ScoreboardCriterion var4 = (ScoreboardCriterion)ScoreboardCriterion.OBJECTIVES.get(var3.getString("CriteriaName"));
            ScoreboardObjective var5 = this.scoreboard.method_4884(var3.getString("Name"), var4);
            var5.setDisplayName(var3.getString("DisplayName"));
        }
    }

    protected void method_4914(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = (NbtCompound)var1.getItem(var2);
            ScoreboardObjective var4 = this.scoreboard.getNullableObjective(var3.getString("Objective"));
            ScoreboardPlayerScore var5 = this.scoreboard.getPlayerScore(var3.getString("Name"), var4);
            var5.setScore(var3.getInt("Score"));
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            MinecraftServer.getServer().getLogManager().warn("Tried to save scoreboard without having a scoreboard...");
        } else {
            var1.put("Objectives", this.serializeObjectives());
            var1.put("PlayerScores", this.method_4916());
            var1.put("Teams", this.serializeTeams());
            this.serializeSlots(var1);
        }
    }

    protected NbtList serializeTeams() {
        NbtList var1 = new NbtList();

        for (Team var4 : this.scoreboard.getTeams()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.method_4854());
            var5.putString("DisplayName", var4.getDisplayName());
            var5.putString("Prefix", var4.getPrefix());
            var5.putString("Suffix", var4.getSuffix());
            var5.putBoolean("AllowFriendlyFire", var4.method_4862());
            var5.putBoolean("SeeFriendlyInvisibles", var4.method_4863());
            NbtList var6 = new NbtList();

            for (String var8 : var4.getPlayerList()) {
                var6.addItem(new NbtString("", var8));
            }

            var5.put("Players", var6);
            var1.addItem(var5);
        }

        return var1;
    }

    protected void serializeSlots(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();
        boolean var3 = false;

        for (int var4 = 0; var4 < 3; var4++) {
            ScoreboardObjective var5 = this.scoreboard.getObjectiveForSlot(var4);
            if (var5 != null) {
                var2.putString("slot_" + var4, var5.getName());
                var3 = true;
            }
        }

        if (var3) {
            var1.put("DisplaySlots", var2);
        }
    }

    protected NbtList serializeObjectives() {
        NbtList var1 = new NbtList();

        for (ScoreboardObjective var4 : this.scoreboard.getObjectives()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.getName());
            var5.putString("CriteriaName", var4.getCriterion().getName());
            var5.putString("DisplayName", var4.getDisplayName());
            var1.addItem(var5);
        }

        return var1;
    }

    protected NbtList method_4916() {
        NbtList var1 = new NbtList();

        for (ScoreboardPlayerScore var4 : this.scoreboard.method_4897()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.getPlayerName());
            var5.putString("Objective", var4.getObjective().getName());
            var5.putInt("Score", var4.getScore());
            var1.addItem(var5);
        }

        return var1;
    }
}

