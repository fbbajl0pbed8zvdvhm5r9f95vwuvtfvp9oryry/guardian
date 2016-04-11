package net.minecraft.server.dedicated.command;

import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class PardonIpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "pardon-ip";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return minecraftServer.getPlayerManager().getIpBans().isEnabled() && super.canUse(minecraftServer, commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.unbanip.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length == 1 && strings[0].length() > 1) {
            Matcher matcher = BanIpCommand.REGEX_PATTERN.matcher(strings[0]);
            if (matcher.matches()) {
                minecraftServer.getPlayerManager().getIpBans().remove(strings[0]);
                sendSuccess(commandSource, this, "commands.unbanip.success", strings[0]);
            } else {
                throw new CommandSyntaxException("commands.unbanip.invalid");
            }
        } else {
            throw new IncorrectUsageException("commands.unbanip.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, minecraftServer.getPlayerManager().getIpBans().getNames()) : Collections.emptyList();
    }
}

