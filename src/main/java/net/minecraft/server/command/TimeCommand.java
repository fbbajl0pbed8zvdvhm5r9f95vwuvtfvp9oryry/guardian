package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;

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
        return var1.sendMessage("commands.time.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 1) {
            if (var2[0].equals("set")) {
                int var4;
                if (var2[1].equals("day")) {
                    var4 = 0;
                } else if (var2[1].equals("night")) {
                    var4 = 12500;
                } else {
                    var4 = parseInt(var1, var2[1], 0);
                }

                this.setTimeOfDay(var1, var4);
                sendSuccess(var1, "commands.time.set", var4);
                return;
            }

            if (var2[0].equals("add")) {
                int var3 = parseInt(var1, var2[1], 0);
                this.addToTimeOfDay(var1, var3);
                sendSuccess(var1, "commands.time.added", var3);
                return;
            }
        }

        throw new IncorrectUsageException("commands.time.usage");
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "set", "add");
        } else {
            return var2.length == 2 && var2[0].equals("set") ? suggestMatching(var2, "day", "night") : null;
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

