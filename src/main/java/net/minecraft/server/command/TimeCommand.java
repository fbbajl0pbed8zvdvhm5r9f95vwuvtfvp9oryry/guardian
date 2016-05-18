package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.time.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length > 1) {
            if ("set".equals(strings[0])) {
                int i;
                if ("day".equals(strings[1])) {
                    i = 1000;
                } else if ("night".equals(strings[1])) {
                    i = 13000;
                } else {
                    i = parseInt(strings[1], 0);
                }

                this.setTimeOfDay(minecraftServer, i);
                sendSuccess(commandSource, this, "commands.time.set", i);
                return;
            }

            if ("add".equals(strings[0])) {
                int l = parseInt(strings[1], 0);
                this.addToTimeOfDay(minecraftServer, l);
                sendSuccess(commandSource, this, "commands.time.added", l);
                return;
            }

            if ("query".equals(strings[0])) {
                if ("daytime".equals(strings[1])) {
                    int m = (int)(commandSource.getCommandSourceWorld().getTimeOfDay() % 24000L);
                    commandSource.addResult(CommandResults.Type.QUERY_RESULT, m);
                    sendSuccess(commandSource, this, "commands.time.query", m);
                    return;
                }

                if ("day".equals(strings[1])) {
                    int n = (int)(commandSource.getCommandSourceWorld().getTimeOfDay() / 24000L % 2147483647L);
                    commandSource.addResult(CommandResults.Type.QUERY_RESULT, n);
                    sendSuccess(commandSource, this, "commands.time.query", n);
                    return;
                }

                if ("gametime".equals(strings[1])) {
                    int o = (int)(commandSource.getCommandSourceWorld().getTime() % 2147483647L);
                    commandSource.addResult(CommandResults.Type.QUERY_RESULT, o);
                    sendSuccess(commandSource, this, "commands.time.query", o);
                    return;
                }
            }
        }

        throw new IncorrectUsageException("commands.time.usage");
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "set", "add", "query");
        } else if (strings.length == 2 && "set".equals(strings[0])) {
            return suggestMatching(strings, "day", "night");
        } else {
            return strings.length == 2 && "query".equals(strings[0]) ? suggestMatching(strings, "daytime", "gametime", "day") : Collections.emptyList();
        }
    }

    protected void setTimeOfDay(MinecraftServer minecraftServer, int i) {
        for (int j = 0; j < minecraftServer.worlds.length; j++) {
            minecraftServer.worlds[j].setTimeOfDay(i);
        }
    }

    protected void addToTimeOfDay(MinecraftServer minecraftServer, int i) {
        for (int j = 0; j < minecraftServer.worlds.length; j++) {
            ServerWorld serverWorld = minecraftServer.worlds[j];
            serverWorld.setTimeOfDay(serverWorld.getTimeOfDay() + i);
        }
    }
}

