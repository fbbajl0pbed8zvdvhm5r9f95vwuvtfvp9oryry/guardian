package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class ExperienceCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "xp";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.xp.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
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

        ServerPlayerEntity var7 = var2.length > 1 ? getPlayer(var1, var2[1]) : getAsPlayer(var1);
        if (var4) {
            var1.method_10786(class_2599.QUERY_RESULT, var7.experienceLevel);
            if (var6) {
                var7.incrementXp(-var5);
                run(var1, this, "commands.xp.success.negative.levels", var5, var7.getTranslationKey());
            } else {
                var7.incrementXp(var5);
                run(var1, this, "commands.xp.success.levels", var5, var7.getTranslationKey());
            }
        } else {
            var1.method_10786(class_2599.QUERY_RESULT, var7.totalExperience);
            if (var6) {
                throw new CommandException("commands.xp.failure.widthdrawXp");
            }

            var7.addExperience(var5);
            run(var1, this, "commands.xp.success", var5, var7.getTranslationKey());
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 2 ? method_2894(var2, this.method_3485()) : null;
    }

    protected String[] method_3485() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 1;
    }
}

