package net.minecraft.command;

import net.minecraft.class_2599;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;

public class CommandStats {
    private static final int SIZE = class_2599.values().length;
    private static final String[] BLANK = new String[SIZE];
    private String[] names = BLANK;
    private String[] objectives = BLANK;

    public void method_10792(CommandSource var1, class_2599 var2, int var3) {
        String var4 = this.names[var2.method_10797()];
        if (var4 != null) {
            String var5;
            try {
                var5 = AbstractCommand.method_10714(var1, var4);
            } catch (EntityNotFoundException var10) {
                return;
            }

            String var6 = this.objectives[var2.method_10797()];
            if (var6 != null) {
                Scoreboard var7 = var1.getWorld().getScoreboard();
                ScoreboardObjective var8 = var7.getNullableObjective(var6);
                if (var8 != null) {
                    if (var7.playerHasObjective(var5, var8)) {
                        ScoreboardPlayerScore var9 = var7.getPlayerScore(var5, var8);
                        var9.setScore(var3);
                    }
                }
            }
        }
    }

    public void fromNbt(NbtCompound var1) {
        if (var1.contains("CommandStats", 10)) {
            NbtCompound var2 = var1.getCompound("CommandStats");

            for (class_2599 var6 : class_2599.values()) {
                String var7 = var6.method_10799() + "Name";
                String var8 = var6.method_10799() + "Objective";
                if (var2.contains(var7, 8) && var2.contains(var8, 8)) {
                    String var9 = var2.getString(var7);
                    String var10 = var2.getString(var8);
                    method_10795(this, var6, var9, var10);
                }
            }
        }
    }

    public void toNbt(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();

        for (class_2599 var6 : class_2599.values()) {
            String var7 = this.names[var6.method_10797()];
            String var8 = this.objectives[var6.method_10797()];
            if (var7 != null && var8 != null) {
                var2.putString(var6.method_10799() + "Name", var7);
                var2.putString(var6.method_10799() + "Objective", var8);
            }
        }

        if (!var2.isEmpty()) {
            var1.put("CommandStats", var2);
        }
    }

    public static void method_10795(CommandStats var0, class_2599 var1, String var2, String var3) {
        if (var2 != null && var2.length() != 0 && var3 != null && var3.length() != 0) {
            if (var0.names == BLANK || var0.objectives == BLANK) {
                var0.names = new String[SIZE];
                var0.objectives = new String[SIZE];
            }

            var0.names[var1.method_10797()] = var2;
            var0.objectives[var1.method_10797()] = var3;
        } else {
            method_10794(var0, var1);
        }
    }

    private static void method_10794(CommandStats var0, class_2599 var1) {
        if (var0.names != BLANK && var0.objectives != BLANK) {
            var0.names[var1.method_10797()] = null;
            var0.objectives[var1.method_10797()] = null;
            boolean var2 = true;

            for (class_2599 var6 : class_2599.values()) {
                if (var0.names[var6.method_10797()] != null && var0.objectives[var6.method_10797()] != null) {
                    var2 = false;
                    break;
                }
            }

            if (var2) {
                var0.names = BLANK;
                var0.objectives = BLANK;
            }
        }
    }

    public void setAllStats(CommandStats var1) {
        for (class_2599 var5 : class_2599.values()) {
            method_10795(this, var5, var1.names[var5.method_10797()], var1.objectives[var5.method_10797()]);
        }
    }
}

