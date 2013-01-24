package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.world.saveddata.SavedData;

public class SavedScoreboardData extends SavedData {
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
            this.readObjectivesFromNbt(var1.getList("Objectives"));
            this.readScoresFromNbt(var1.getList("PlayerScores"));
            if (var1.contains("DisplaySlots")) {
                NbtCompound var2 = var1.getCompound("DisplaySlots");

                for (int var3 = 0; var3 < 2; var3++) {
                    if (var2.contains("slot_" + var3)) {
                        String var4 = var2.getString("slot_" + var3);
                        ScoreboardObjective var5 = this.scoreboard.getObjective(var4);
                        this.scoreboard.setDisplayObjective(var3, var5);
                    }
                }
            }
        }
    }

    protected void readObjectivesFromNbt(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = (NbtCompound)var1.get(var2);
            ScoreboardCriterion var4 = (ScoreboardCriterion)ScoreboardCriterion.BY_NAME.get(var3.getString("CriteriaName"));
            ScoreboardObjective var5 = this.scoreboard.createObjective(var3.getString("Name"), var4);
            var5.setDisplayName(var3.getString("DisplayName"));
        }
    }

    protected void readScoresFromNbt(NbtList var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = (NbtCompound)var1.get(var2);
            ScoreboardObjective var4 = this.scoreboard.getObjective(var3.getString("Objective"));
            ScoreboardScore var5 = this.scoreboard.getScore(var3.getString("Name"), var4);
            var5.set(var3.getInt("Score"));
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        if (this.scoreboard == null) {
            System.out.println("Tried to save scoreboard without having a scoreboard...");
        } else {
            var1.put("Objectives", this.objectivesToNbt());
            var1.put("PlayerScores", this.scoresToNbt());
            NbtCompound var2 = new NbtCompound();
            boolean var3 = false;

            for (int var4 = 0; var4 < 2; var4++) {
                ScoreboardObjective var5 = this.scoreboard.getDisplayObjective(var4);
                if (var5 != null) {
                    var2.putString("slot_" + var4, var5.getName());
                    var3 = true;
                }
            }

            if (var3) {
                var1.putCompound("DisplaySlots", var2);
            }
        }
    }

    protected NbtList objectivesToNbt() {
        NbtList var1 = new NbtList();

        for (ScoreboardObjective var4 : this.scoreboard.getObjectives()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.getName());
            var5.putString("CriteriaName", var4.getCriterion().getName());
            var5.putString("DisplayName", var4.getDisplayName());
            var1.addElement(var5);
        }

        return var1;
    }

    protected NbtList scoresToNbt() {
        NbtList var1 = new NbtList();

        for (ScoreboardScore var4 : this.scoreboard.getScores()) {
            NbtCompound var5 = new NbtCompound();
            var5.putString("Name", var4.getOwner());
            var5.putString("Objective", var4.getObjective().getName());
            var5.putInt("Score", var4.get());
            var1.addElement(var5);
        }

        return var1;
    }
}

