package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedScoreboardData extends SavedData {
    private static final Logger LOGGER = LogManager.getLogger();
    private Scoreboard scoreboard;
    private NbtCompound nbt;

    public SavedScoreboardData() {
        this("scoreboard");
    }

    public SavedScoreboardData(String var1) {
        super(var1);
    }

    public void setScoreboard(Scoreboard var1) {
        this.scoreboard = var1;
        if (this.nbt != null) {
            this.readNbt(this.nbt);
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            this.nbt = var1;
        } else {
            this.readObjectivesFromNbt(var1.getList("Objectives", 10));
            this.readScoresFromNbt(var1.getList("PlayerScores", 10));
            if (var1.contains("DisplaySlots", 10)) {
                this.readDisplaySlotsFromNbt(var1.getCompound("DisplaySlots"));
            }

            if (var1.contains("Teams", 9)) {
                this.readTeamsFromNbt(var1.getList("Teams", 10));
            }
        }
    }

    protected void readTeamsFromNbt(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            Team var4 = this.scoreboard.addTeam(var3.getString("Name"));
            var4.setDisplayName(var3.getString("DisplayName"));
            if (var3.contains("TeamColor", 8)) {
                var4.setColor(Formatting.byName(var3.getString("TeamColor")));
            }

            var4.setPrefix(var3.getString("Prefix"));
            var4.setSuffix(var3.getString("Suffix"));
            if (var3.contains("AllowFriendlyFire", 99)) {
                var4.setAllowFriendlyFire(var3.getBoolean("AllowFriendlyFire"));
            }

            if (var3.contains("SeeFriendlyInvisibles", 99)) {
                var4.setShowFriendlyInvisibles(var3.getBoolean("SeeFriendlyInvisibles"));
            }

            if (var3.contains("NameTagVisibility", 8)) {
                AbstractTeam__Visibility var5 = AbstractTeam__Visibility.byKey(var3.getString("NameTagVisibility"));
                if (var5 != null) {
                    var4.setNameTagVisibility(var5);
                }
            }

            if (var3.contains("DeathMessageVisibility", 8)) {
                AbstractTeam__Visibility var6 = AbstractTeam__Visibility.byKey(var3.getString("DeathMessageVisibility"));
                if (var6 != null) {
                    var4.setDeathMessageVisibility(var6);
                }
            }

            this.readTeamMembersFromNbt(var4, var3.getList("Players", 8));
        }
    }

    protected void readTeamMembersFromNbt(Team var1, NbtList var2) {
        for (int var3 = 0; var3 < var2.size(); var3++) {
            this.scoreboard.addMemberToTeam(var2.getString(var3), var1.getName());
        }
    }

    protected void readDisplaySlotsFromNbt(NbtCompound var1) {
        for (int var2 = 0; var2 < 19; var2++) {
            if (var1.contains("slot_" + var2, 8)) {
                String var3 = var1.getString("slot_" + var2);
                ScoreboardObjective var4 = this.scoreboard.getObjective(var3);
                this.scoreboard.setDisplayObjective(var2, var4);
            }
        }
    }

    protected void readObjectivesFromNbt(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            ScoreboardCriterion var4 = (ScoreboardCriterion)ScoreboardCriterion.BY_NAME.get(var3.getString("CriteriaName"));
            if (var4 != null) {
                ScoreboardObjective var5 = this.scoreboard.createObjective(var3.getString("Name"), var4);
                var5.setDisplayName(var3.getString("DisplayName"));
                var5.setRenderType(ScoreboardCriterion__RenderType.byKey(var3.getString("RenderType")));
            }
        }
    }

    protected void readScoresFromNbt(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            ScoreboardObjective var4 = this.scoreboard.getObjective(var3.getString("Objective"));
            ScoreboardScore var5 = this.scoreboard.getScore(var3.getString("Name"), var4);
            var5.set(var3.getInt("Score"));
            if (var3.contains("Locked")) {
                var5.setLocked(var3.getBoolean("Locked"));
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
        } else {
            var1.put("Objectives", this.objectivesToNbt());
            var1.put("PlayerScores", this.scoresToNbt());
            var1.put("Teams", this.teamsToNbt());
            this.writeDisplaySlots(var1);
        }
    }

    protected NbtList teamsToNbt() {
        NbtList var1 = new NbtList();

        for (Team var4 : this.scoreboard.getTeams()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.getName());
            var5.putString("DisplayName", var4.getDisplayName());
            if (var4.getColor().getId() >= 0) {
                var5.putString("TeamColor", var4.getColor().getName());
            }

            var5.putString("Prefix", var4.getPrefix());
            var5.putString("Suffix", var4.getSuffix());
            var5.putBoolean("AllowFriendlyFire", var4.allowFriendlyFire());
            var5.putBoolean("SeeFriendlyInvisibles", var4.showFriendlyInvisibles());
            var5.putString("NameTagVisibility", var4.getNameTagVisibility().key);
            var5.putString("DeathMessageVisibility", var4.getDeathMessageVisibility().key);
            NbtList var6 = new NbtList();

            for (String var8 : var4.getMembers()) {
                var6.addElement(new NbtString(var8));
            }

            var5.put("Players", var6);
            var1.addElement(var5);
        }

        return var1;
    }

    protected void writeDisplaySlots(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();
        boolean var3 = false;

        for (int var4 = 0; var4 < 19; var4++) {
            ScoreboardObjective var5 = this.scoreboard.getDisplayObjective(var4);
            if (var5 != null) {
                var2.putString("slot_" + var4, var5.getName());
                var3 = true;
            }
        }

        if (var3) {
            var1.put("DisplaySlots", var2);
        }
    }

    protected NbtList objectivesToNbt() {
        NbtList var1 = new NbtList();

        for (ScoreboardObjective var4 : this.scoreboard.getObjectives()) {
            if (var4.getCriterion() != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putString("Name", var4.getName());
                var5.putString("CriteriaName", var4.getCriterion().getName());
                var5.putString("DisplayName", var4.getDisplayName());
                var5.putString("RenderType", var4.getRenderType().getKey());
                var1.addElement(var5);
            }
        }

        return var1;
    }

    protected NbtList scoresToNbt() {
        NbtList var1 = new NbtList();

        for (ScoreboardScore var4 : this.scoreboard.getScores()) {
            if (var4.getObjective() != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putString("Name", var4.getOwner());
                var5.putString("Objective", var4.getObjective().getName());
                var5.putInt("Score", var4.get());
                var5.putBoolean("Locked", var4.isLocked());
                var1.addElement(var5);
            }
        }

        return var1;
    }
}

