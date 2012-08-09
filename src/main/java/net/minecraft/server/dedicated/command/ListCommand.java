package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;

public class ListCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "list";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        var1.sendMessage(
            var1.sendMessage("commands.players.list", MinecraftServer.getInstance().getPlayerCount(), MinecraftServer.getInstance().getMaxPlayerCount())
        );
        var1.sendMessage(MinecraftServer.getInstance().getPlayerManager().listNames());
    }
}

