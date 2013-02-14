package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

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
        return var1.sendMessage("commands.xp.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.xp.usage");
        }

        String var4 = var2[0];
        boolean var5 = var4.endsWith("l") || var4.endsWith("L");
        if (var5 && var4.length() > 1) {
            var4 = var4.substring(0, var4.length() - 1);
        }

        int var6 = parseInt(var1, var4);
        boolean var7 = var6 < 0;
        if (var7) {
            var6 *= -1;
        }

        ServerPlayerEntity var3;
        if (var2.length > 1) {
            var3 = parsePlayer(var1, var2[1]);
        } else {
            var3 = asPlayer(var1);
        }

        if (var5) {
            if (var7) {
                var3.addXp(-var6);
                sendSuccess(var1, "commands.xp.success.negative.levels", var6, var3.getName());
            } else {
                var3.addXp(var6);
                sendSuccess(var1, "commands.xp.success.levels", var6, var3.getName());
            }
        } else {
            if (var7) {
                throw new IncorrectUsageException("commands.xp.failure.widthdrawXp");
            }

            var3.increaseXp(var6);
            sendSuccess(var1, "commands.xp.success", var6, var3.getName());
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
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

