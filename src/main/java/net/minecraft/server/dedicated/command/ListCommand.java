package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;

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
    public String getUsage(CommandSource var1) {
        return "commands.players.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        var1.sendMessage(
            Text.translatable("commands.players.list", MinecraftServer.getInstance().getPlayerCount(), MinecraftServer.getInstance().getMaxPlayerCount())
        );
        var1.sendMessage(Text.literal(MinecraftServer.getInstance().getPlayerManager().listNames()));
    }
}

