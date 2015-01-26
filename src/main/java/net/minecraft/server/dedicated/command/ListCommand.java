package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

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
    public String getUsage(CommandSource commandSource) {
        return "commands.players.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        int i = MinecraftServer.getInstance().getPlayerCount();
        commandSource.sendMessage(new TranslatableText("commands.players.list", i, MinecraftServer.getInstance().getMaxPlayerCount()));
        commandSource.sendMessage(
            new LiteralText(MinecraftServer.getInstance().getPlayerManager().listNames(strings.length > 0 && "uuids".equalsIgnoreCase(strings[0])))
        );
        commandSource.addResult(CommandResults.Type.QUERY_RESULT, i);
    }
}

