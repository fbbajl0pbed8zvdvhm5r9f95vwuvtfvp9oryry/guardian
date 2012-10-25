package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;

public class ListCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "list";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        var1.method_3331(
            var1.translate("commands.players.list", MinecraftServer.getServer().getCurrentPlayerCount(), MinecraftServer.getServer().getMaxPlayerCount())
        );
        var1.method_3331(MinecraftServer.getServer().getPlayerManager().method_1999());
    }
}

