package net.minecraft.server.dedicated.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;

public class StopCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "stop";
    }

    @Override
    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.stop.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        method_2890(var1, "commands.stop.start");
        MinecraftServer.getServer().stopRunning();
    }
}

