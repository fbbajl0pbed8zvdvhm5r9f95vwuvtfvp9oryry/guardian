package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class TimeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "time";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.time.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 1) {
            if (var2[0].equals("set")) {
                int var6;
                if (var2[1].equals("day")) {
                    var6 = 1000;
                } else if (var2[1].equals("night")) {
                    var6 = 13000;
                } else {
                    var6 = parseInt(var2[1], 0);
                }

                this.setTimeOfDay(var1, var6);
                sendSuccess(var1, this, "commands.time.set", var6);
                return;
            }

            if (var2[0].equals("add")) {
                int var5 = parseInt(var2[1], 0);
                this.addToTimeOfDay(var1, var5);
                sendSuccess(var1, this, "commands.time.added", var5);
                return;
            }

            if (var2[0].equals("query")) {
                if (var2[1].equals("daytime")) {
                    int var4 = (int)(var1.getCommandSourceWorld().getTimeOfDay() % 2147483647L);
                    var1.addResult(CommandResults__Type.QUERY_RESULT, var4);
                    sendSuccess(var1, this, "commands.time.query", var4);
                    return;
                }

                if (var2[1].equals("gametime")) {
                    int var3 = (int)(var1.getCommandSourceWorld().getTime() % 2147483647L);
                    var1.addResult(CommandResults__Type.QUERY_RESULT, var3);
                    sendSuccess(var1, this, "commands.time.query", var3);
                    return;
                }
            }
        }

        throw new IncorrectUsageException("commands.time.usage");
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, "set", "add", "query");
        } else if (var2.length == 2 && var2[0].equals("set")) {
            return suggestMatching(var2, "day", "night");
        } else {
            return var2.length == 2 && var2[0].equals("query") ? suggestMatching(var2, "daytime", "gametime") : null;
        }
    }

    protected void setTimeOfDay(CommandSource var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.getInstance().worlds.length; var3++) {
            MinecraftServer.getInstance().worlds[var3].setTimeOfDay(var2);
        }
    }

    protected void addToTimeOfDay(CommandSource var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.getInstance().worlds.length; var3++) {
            ServerWorld var4 = MinecraftServer.getInstance().worlds[var3];
            var4.setTimeOfDay(var4.getTimeOfDay() + var2);
        }
    }
}

