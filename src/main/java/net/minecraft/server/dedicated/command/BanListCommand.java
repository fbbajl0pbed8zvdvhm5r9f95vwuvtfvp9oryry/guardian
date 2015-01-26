package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BanListCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "banlist";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canUse(CommandSource commandSource) {
        return (
                MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled()
                    || MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled()
            )
            && super.canUse(commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.banlist.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings[0].equalsIgnoreCase("ips")) {
            commandSource.sendMessage(
                new TranslatableText("commands.banlist.ips", MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames().length)
            );
            commandSource.sendMessage(new LiteralText(listArgs(MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames())));
        } else {
            commandSource.sendMessage(
                new TranslatableText("commands.banlist.players", MinecraftServer.getInstance().getPlayerManager().getBans().getNames().length)
            );
            commandSource.sendMessage(new LiteralText(listArgs(MinecraftServer.getInstance().getPlayerManager().getBans().getNames())));
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "players", "ips") : null;
    }
}

