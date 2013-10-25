package net.minecraft.server.dedicated.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;

public class SetIdleTimeoutCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "setidletimeout";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.setidletimeout.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            int var3 = method_2888(var1, var2[0], 0);
            MinecraftServer.getServer().setPlayerIdleTimeout(var3);
            method_2890(var1, "commands.setidletimeout.success", var3);
        } else {
            throw new IncorrectUsageException("commands.setidletimeout.usage");
        }
    }
}

