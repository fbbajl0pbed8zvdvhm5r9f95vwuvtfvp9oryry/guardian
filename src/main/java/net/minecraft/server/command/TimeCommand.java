package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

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
        return var1.translate("commands.time.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 1) {
            if (var2[0].equals("set")) {
                int var4;
                if (var2[1].equals("day")) {
                    var4 = 0;
                } else if (var2[1].equals("night")) {
                    var4 = 12500;
                } else {
                    var4 = method_2888(var1, var2[1], 0);
                }

                this.method_14(var1, var4);
                method_2890(var1, "commands.time.set", var4);
                return;
            }

            if (var2[0].equals("add")) {
                int var3 = method_2888(var1, var2[1], 0);
                this.method_15(var1, var3);
                method_2890(var1, "commands.time.added", var3);
                return;
            }
        }

        throw new IncorrectUsageException("commands.time.usage");
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, "set", "add");
        } else {
            return var2.length == 2 && var2[0].equals("set") ? method_2894(var2, "day", "night") : null;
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

