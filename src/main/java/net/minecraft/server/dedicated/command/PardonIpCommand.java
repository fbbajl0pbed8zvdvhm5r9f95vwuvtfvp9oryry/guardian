package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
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
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.unbanip.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 1) {
            Matcher var3 = BanIpCommand.REGEX_PATTERN.matcher(var2[0]);
            if (var3.matches()) {
                MinecraftServer.getInstance().getPlayerManager().getIpBans().remove(var2[0]);
                sendSuccess(var1, this, "commands.unbanip.success", var2[0]);
            } else {
                throw new CommandSyntaxException("commands.unbanip.invalid");
            }
        } else {
            throw new IncorrectUsageException("commands.unbanip.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames()) : null;
    }
}

