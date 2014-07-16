package net.minecraft.server.command.source;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.EntityNotFoundException;

public class CommandResults {
    private static final int TYPE_COUNT = CommandResults__Type.values().length;
    private static final String[] EMPTY = new String[TYPE_COUNT];
    private String[] lastSourceByType = EMPTY;
    private String[] lastObjectiveByType = EMPTY;

    public void add(CommandSource var1, CommandResults__Type var2, int var3) {
        String var4 = this.lastSourceByType[var2.getId()];
        if (var4 != null) {
            String var5;
            try {
                var5 = AbstractCommand.parseEntityName(var1, var4);
            } catch (EntityNotFoundException var10) {
                return;
            }

            String var6 = this.lastObjectiveByType[var2.getId()];
            if (var6 != null) {
                Scoreboard var7 = var1.getCommandSourceWorld().getScoreboard();
                ScoreboardObjective var8 = var7.getObjective(var6);
                if (var8 != null) {
                    if (var7.hasScore(var5, var8)) {
                        ScoreboardScore var9 = var7.getScore(var5, var8);
                        var9.set(var3);
                    }
                }
            }
        }
    }

    public void readNbt(NbtCompound var1) {
        if (var1.contains("CommandStats", 10)) {
            NbtCompound var2 = var1.getCompound("CommandStats");

            for (CommandResults__Type var6 : CommandResults__Type.values()) {
                String var7 = var6.getName() + "Name";
                String var8 = var6.getName() + "Objective";
                if (var2.contains(var7, 8) && var2.contains(var8, 8)) {
                    String var9 = var2.getString(var7);
                    String var10 = var2.getString(var8);
                    updateSourceAndObjective(this, var6, var9, var10);
                }
            }
        }
    }

    public void writeNbt(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();

        for (CommandResults__Type var6 : CommandResults__Type.values()) {
            String var7 = this.lastSourceByType[var6.getId()];
            String var8 = this.lastObjectiveByType[var6.getId()];
            if (var7 != null && var8 != null) {
                var2.putString(var6.getName() + "Name", var7);
                var2.putString(var6.getName() + "Objective", var8);
            }
        }

        if (!var2.isEmpty()) {
            var1.put("CommandStats", var2);
        }
    }

    public static void updateSourceAndObjective(CommandResults var0, CommandResults__Type var1, String var2, String var3) {
        if (var2 != null && var2.length() != 0 && var3 != null && var3.length() != 0) {
            if (var0.lastSourceByType == EMPTY || var0.lastObjectiveByType == EMPTY) {
                var0.lastSourceByType = new String[TYPE_COUNT];
                var0.lastObjectiveByType = new String[TYPE_COUNT];
            }

            var0.lastSourceByType[var1.getId()] = var2;
            var0.lastObjectiveByType[var1.getId()] = var3;
        } else {
            clearSourceAndObjective(var0, var1);
        }
    }

    private static void clearSourceAndObjective(CommandResults var0, CommandResults__Type var1) {
        if (var0.lastSourceByType != EMPTY && var0.lastObjectiveByType != EMPTY) {
            var0.lastSourceByType[var1.getId()] = null;
            var0.lastObjectiveByType[var1.getId()] = null;
            boolean var2 = true;

            for (CommandResults__Type var6 : CommandResults__Type.values()) {
                if (var0.lastSourceByType[var6.getId()] != null && var0.lastObjectiveByType[var6.getId()] != null) {
                    var2 = false;
                    break;
                }
            }

            if (var2) {
                var0.lastSourceByType = EMPTY;
                var0.lastObjectiveByType = EMPTY;
            }
        }
    }

    public void copy(CommandResults var1) {
        for (CommandResults__Type var5 : CommandResults__Type.values()) {
            updateSourceAndObjective(this, var5, var1.lastSourceByType[var5.getId()], var1.lastObjectiveByType[var5.getId()]);
        }
    }
}

