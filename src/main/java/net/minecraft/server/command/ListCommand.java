package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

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
        var1.sendMessage(
            new TranslatableText("commands.players.list", MinecraftServer.getServer().getCurrentPlayerCount(), MinecraftServer.getServer().getMaxPlayerCount())
        );
        var1.sendMessage(new LiteralText(MinecraftServer.getServer().getPlayerManager().method_8226(var2.length > 0 && "uuids".equalsIgnoreCase(var2[0]))));
    }
}

