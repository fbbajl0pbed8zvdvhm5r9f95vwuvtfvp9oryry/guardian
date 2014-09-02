package net.minecraft.scoreboard;

import net.minecraft.class_2290;
import net.minecraft.class_2292;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Formatting;
import net.minecraft.world.PersistentState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardState extends PersistentState {
    private static final Logger LOGGER = LogManager.getLogger();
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
            this.method_4912(var1.getList("Objectives", 10));
            this.method_4914(var1.getList("PlayerScores", 10));
            if (var1.contains("DisplaySlots", 10)) {
                this.deserializeDisplaySlots(var1.getCompound("DisplaySlots"));
            }

            if (var1.contains("Teams", 9)) {
                this.deserializeTeams(var1.getList("Teams", 10));
            }
        }
    }

    protected void deserializeTeams(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            Team var4 = this.scoreboard.addTeam(var3.getString("Name"));
            var4.setDisplayName(var3.getString("DisplayName"));
            if (var3.contains("TeamColor", 8)) {
                var4.setFormatting(Formatting.byName(var3.getString("TeamColor")));
            }

            var4.setPrefix(var3.getString("Prefix"));
            var4.setSuffix(var3.getString("Suffix"));
            if (var3.contains("AllowFriendlyFire", 99)) {
                var4.setFriendlyFireAllowed(var3.getBoolean("AllowFriendlyFire"));
            }

            if (var3.contains("SeeFriendlyInvisibles", 99)) {
                var4.setShowFriendlyInvisibles(var3.getBoolean("SeeFriendlyInvisibles"));
            }

            if (var3.contains("NameTagVisibility", 8)) {
                class_2290 var5 = class_2290.method_9366(var3.getString("NameTagVisibility"));
                if (var5 != null) {
                    var4.method_9353(var5);
                }
            }

            if (var3.contains("DeathMessageVisibility", 8)) {
                class_2290 var6 = class_2290.method_9366(var3.getString("DeathMessageVisibility"));
                if (var6 != null) {
                    var4.method_9354(var6);
                }
            }

            this.deserializeTeamPlayers(var4, var3.getList("Players", 8));
        }
    }

    protected void deserializeTeamPlayers(Team var1, NbtList var2) {
        for (int var3 = 0; var3 < var2.size(); var3++) {
            this.scoreboard.addPlayerToTeam(var2.getString(var3), var1.getName());
        }
    }

    protected void deserializeDisplaySlots(NbtCompound var1) {
        for (int var2 = 0; var2 < 19; var2++) {
            if (var1.contains("slot_" + var2, 8)) {
                String var3 = var1.getString("slot_" + var2);
                ScoreboardObjective var4 = this.scoreboard.getNullableObjective(var3);
                this.scoreboard.setObjectiveSlot(var2, var4);
            }
        }
    }

    protected void method_4912(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            ScoreboardCriterion var4 = (ScoreboardCriterion)ScoreboardCriterion.OBJECTIVES.get(var3.getString("CriteriaName"));
            if (var4 != null) {
                ScoreboardObjective var5 = this.scoreboard.method_4884(var3.getString("Name"), var4);
                var5.setDisplayName(var3.getString("DisplayName"));
                var5.method_9350(class_2292.method_9369(var3.getString("RenderType")));
            }
        }
    }

    protected void method_4914(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            ScoreboardObjective var4 = this.scoreboard.getNullableObjective(var3.getString("Objective"));
            ScoreboardPlayerScore var5 = this.scoreboard.getPlayerScore(var3.getString("Name"), var4);
            var5.setScore(var3.getInt("Score"));
            if (var3.contains("Locked")) {
                var5.setLocked(var3.getBoolean("Locked"));
            }
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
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
            var5.putString("Name", var4.getName());
            var5.putString("DisplayName", var4.getDisplayName());
            if (var4.getFormatting().getColorIndex() >= 0) {
                var5.putString("TeamColor", var4.getFormatting().getName());
            }

            var5.putString("Prefix", var4.getPrefix());
            var5.putString("Suffix", var4.getSuffix());
            var5.putBoolean("AllowFriendlyFire", var4.isFriendlyFireAllowed());
            var5.putBoolean("SeeFriendlyInvisibles", var4.shouldShowFriendlyInvisibles());
            var5.putString("NameTagVisibility", var4.method_9363().field_10281);
            var5.putString("DeathMessageVisibility", var4.method_9364().field_10281);
            NbtList var6 = new NbtList();

            for (String var8 : var4.getPlayerList()) {
                var6.add(new NbtString(var8));
            }

            var5.put("Players", var6);
            var1.add(var5);
        }

        return var1;
    }

    protected void serializeSlots(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();
        boolean var3 = false;

        for (int var4 = 0; var4 < 19; var4++) {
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
            if (var4.getCriterion() != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putString("Name", var4.getName());
                var5.putString("CriteriaName", var4.getCriterion().getName());
                var5.putString("DisplayName", var4.getDisplayName());
                var5.putString("RenderType", var4.method_9351().method_9368());
                var1.add(var5);
            }
        }

        return var1;
    }

    protected NbtList method_4916() {
        NbtList var1 = new NbtList();

        for (ScoreboardPlayerScore var4 : this.scoreboard.method_4897()) {
            if (var4.getObjective() != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putString("Name", var4.getPlayerName());
                var5.putString("Objective", var4.getObjective().getName());
                var5.putInt("Score", var4.getScore());
                var5.putBoolean("Locked", var4.isLocked());
                var1.add(var5);
            }
        }

        return var1;
    }
}

