package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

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
        return var1.translate("commands.xp.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.xp.usage");
        }

        String var4 = var2[0];
        boolean var5 = var4.endsWith("l") || var4.endsWith("L");
        if (var5 && var4.length() > 1) {
            var4 = var4.substring(0, var4.length() - 1);
        }

        int var6 = getInt(var1, var4);
        boolean var7 = var6 < 0;
        if (var7) {
            var6 *= -1;
        }

        ServerPlayerEntity var3;
        if (var2.length > 1) {
            var3 = getPlayer(var1, var2[1]);
        } else {
            var3 = getAsPlayer(var1);
        }

        if (var5) {
            if (var7) {
                var3.incrementXp(-var6);
                method_2890(var1, "commands.xp.success.negative.levels", var6, var3.getTranslationKey());
            } else {
                var3.incrementXp(var6);
                method_2890(var1, "commands.xp.success.levels", var6, var3.getTranslationKey());
            }
        } else {
            if (var7) {
                throw new IncorrectUsageException("commands.xp.failure.widthdrawXp");
            }

            var3.addExperience(var6);
            method_2890(var1, "commands.xp.success", var6, var3.getTranslationKey());
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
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

