package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class TimeCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "time";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.time.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 1) {
            if (var2[0].equals("set")) {
                int var6;
                if (var2[1].equals("day")) {
                    var6 = 1000;
                } else if (var2[1].equals("night")) {
                    var6 = 13000;
                } else {
                    var6 = parseClampedInt(var2[1], 0);
                }

                this.method_14(var1, var6);
                run(var1, this, "commands.time.set", var6);
                return;
            }

            if (var2[0].equals("add")) {
                int var5 = parseClampedInt(var2[1], 0);
                this.method_15(var1, var5);
                run(var1, this, "commands.time.added", var5);
                return;
            }

            if (var2[0].equals("query")) {
                if (var2[1].equals("daytime")) {
                    int var4 = (int)(var1.getWorld().getTimeOfDay() % 2147483647L);
                    var1.method_10786(class_2599.QUERY_RESULT, var4);
                    run(var1, this, "commands.time.query", var4);
                    return;
                }

                if (var2[1].equals("gametime")) {
                    int var3 = (int)(var1.getWorld().getLastUpdateTime() % 2147483647L);
                    var1.method_10786(class_2599.QUERY_RESULT, var3);
                    run(var1, this, "commands.time.query", var3);
                    return;
                }
            }
        }

        throw new IncorrectUsageException("commands.time.usage");
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, "set", "add", "query");
        } else if (var2.length == 2 && var2[0].equals("set")) {
            return method_2894(var2, "day", "night");
        } else {
            return var2.length == 2 && var2[0].equals("query") ? method_2894(var2, "daytime", "gametime") : null;
        }
    }

    protected void method_14(CommandSource var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.getServer().worlds.length; var3++) {
            MinecraftServer.getServer().worlds[var3].setTimeOfDay(var2);
        }
    }

    protected void method_15(CommandSource var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.getServer().worlds.length; var3++) {
            ServerWorld var4 = MinecraftServer.getServer().worlds[var3];
            var4.setTimeOfDay(var4.getTimeOfDay() + var2);
        }
    }
}

