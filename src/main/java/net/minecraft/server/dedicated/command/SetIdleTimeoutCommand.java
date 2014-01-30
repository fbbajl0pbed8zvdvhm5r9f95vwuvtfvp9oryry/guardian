package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class SetIdleTimeoutCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setidletimeout";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.setidletimeout.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            int var3 = parseInt(var2[0], 0);
            MinecraftServer.getInstance().setPlayerIdleTimeout(var3);
            sendSuccess(var1, this, "commands.setidletimeout.success", var3);
        } else {
            throw new IncorrectUsageException("commands.setidletimeout.usage");
        }
    }
}

