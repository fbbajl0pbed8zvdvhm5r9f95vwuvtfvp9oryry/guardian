package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;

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
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.players.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        var1.method_5505(
            ChatMessage.createTranslateMessage(
                "commands.players.list", MinecraftServer.getServer().getCurrentPlayerCount(), MinecraftServer.getServer().getMaxPlayerCount()
            )
        );
        var1.method_5505(ChatMessage.createTextMessage(MinecraftServer.getServer().getPlayerManager().method_1999()));
    }
}

