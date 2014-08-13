package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class KickCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "kick";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.kick.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 1) {
            ServerPlayerEntity var3 = MinecraftServer.getInstance().getPlayerManager().get(var2[0]);
            String var4 = "Kicked by an operator.";
            boolean var5 = false;
            if (var3 == null) {
                throw new PlayerNotFoundException();
            }

            if (var2.length >= 2) {
                var4 = parseText(var1, var2, 1).getString();
                var5 = true;
            }

            var3.networkHandler.disconnect(var4);
            if (var5) {
                sendSuccess(var1, this, "commands.kick.success.reason", var3.getName(), var4);
            } else {
                sendSuccess(var1, this, "commands.kick.success", var3.getName());
            }
        } else {
            throw new IncorrectUsageException("commands.kick.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

