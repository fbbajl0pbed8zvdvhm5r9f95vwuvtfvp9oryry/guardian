package net.minecraft.server.dedicated.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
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
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return (minecraftServer.getPlayerManager().getIpBans().isEnabled() || minecraftServer.getPlayerManager().getBans().isEnabled())
            && super.canUse(minecraftServer, commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.banlist.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings[0].equalsIgnoreCase("ips")) {
            commandSource.sendMessage(new TranslatableText("commands.banlist.ips", minecraftServer.getPlayerManager().getIpBans().getNames().length));
            commandSource.sendMessage(new LiteralText(listArgs(minecraftServer.getPlayerManager().getIpBans().getNames())));
        } else {
            commandSource.sendMessage(new TranslatableText("commands.banlist.players", minecraftServer.getPlayerManager().getBans().getNames().length));
            commandSource.sendMessage(new LiteralText(listArgs(minecraftServer.getPlayerManager().getBans().getNames())));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "players", "ips") : Collections.emptyList();
    }
}

