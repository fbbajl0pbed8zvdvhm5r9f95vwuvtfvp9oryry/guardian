package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class KickCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "kick";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.kick.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 1) {
            ServerPlayerEntity var3 = MinecraftServer.getServer().getPlayerManager().getPlayer(var2[0]);
            String var4 = "Kicked by an operator.";
            boolean var5 = false;
            if (var3 == null) {
                throw new PlayerNotFoundException();
            }

            if (var2.length >= 2) {
                var4 = method_4635(var1, var2, 1).asUnformattedString();
                var5 = true;
            }

            var3.networkHandler.disconnect(var4);
            if (var5) {
                run(var1, this, "commands.kick.success.reason", var3.getTranslationKey(), var4);
            } else {
                run(var1, this, "commands.kick.success", var3.getTranslationKey());
            }
        } else {
            throw new IncorrectUsageException("commands.kick.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

