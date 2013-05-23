package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;

public class StopCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "stop";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.stop.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        sendSuccess(var1, "commands.stop.start");
        MinecraftServer.getInstance().stop();
    }
}

