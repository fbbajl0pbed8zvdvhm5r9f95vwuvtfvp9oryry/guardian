package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class PardonCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "pardon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.unban.usage";
    }

    @Override
    public boolean canUse(CommandSource commandSource) {
        return MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled() && super.canUse(commandSource);
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length == 1 && strings[0].length() > 0) {
            MinecraftServer minecraftServer = MinecraftServer.getInstance();
            GameProfile gameProfile = minecraftServer.getPlayerManager().getBans().getProfile(strings[0]);
            if (gameProfile == null) {
                throw new CommandException("commands.unban.failed", strings[0]);
            }

            minecraftServer.getPlayerManager().getBans().remove(gameProfile);
            sendSuccess(commandSource, this, "commands.unban.success", strings[0]);
        } else {
            throw new IncorrectUsageException("commands.unban.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, MinecraftServer.getInstance().getPlayerManager().getBans().getNames()) : null;
    }
}

