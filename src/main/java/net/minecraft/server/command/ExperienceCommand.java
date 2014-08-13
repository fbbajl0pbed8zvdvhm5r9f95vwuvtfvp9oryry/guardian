package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class ExperienceCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "xp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.xp.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.xp.usage");
        }

        String var3 = var2[0];
        boolean var4 = var3.endsWith("l") || var3.endsWith("L");
        if (var4 && var3.length() > 1) {
            var3 = var3.substring(0, var3.length() - 1);
        }

        int var5 = parseInt(var3);
        boolean var6 = var5 < 0;
        if (var6) {
            var5 *= -1;
        }

        ServerPlayerEntity var7 = var2.length > 1 ? parsePlayer(var1, var2[1]) : asPlayer(var1);
        if (var4) {
            var1.addResult(CommandResults__Type.QUERY_RESULT, var7.xpLevel);
            if (var6) {
                var7.addXp(-var5);
                sendSuccess(var1, this, "commands.xp.success.negative.levels", var5, var7.getName());
            } else {
                var7.addXp(var5);
                sendSuccess(var1, this, "commands.xp.success.levels", var5, var7.getName());
            }
        } else {
            var1.addResult(CommandResults__Type.QUERY_RESULT, var7.xp);
            if (var6) {
                throw new CommandException("commands.xp.failure.widthdrawXp");
            }

            var7.increaseXp(var5);
            sendSuccess(var1, this, "commands.xp.success", var5, var7.getName());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 2 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 1;
    }
}

