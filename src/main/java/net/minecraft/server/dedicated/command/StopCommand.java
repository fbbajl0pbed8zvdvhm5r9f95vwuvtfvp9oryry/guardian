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
    public String getUsage(CommandSource var1) {
        return "commands.stop.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (MinecraftServer.getInstance().worlds != null) {
            sendSuccess(var1, this, "commands.stop.start");
        }

        MinecraftServer.getInstance().stop();
    }
}

