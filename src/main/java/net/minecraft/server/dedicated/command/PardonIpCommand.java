package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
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
    public boolean canUse(CommandSource commandSource) {
        return MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled() && super.canUse(commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.unbanip.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length == 1 && strings[0].length() > 1) {
            Matcher matcher = BanIpCommand.REGEX_PATTERN.matcher(strings[0]);
            if (matcher.matches()) {
                MinecraftServer.getInstance().getPlayerManager().getIpBans().remove(strings[0]);
                sendSuccess(commandSource, this, "commands.unbanip.success", strings[0]);
            } else {
                throw new CommandSyntaxException("commands.unbanip.invalid");
            }
        } else {
            throw new IncorrectUsageException("commands.unbanip.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames()) : null;
    }
}

