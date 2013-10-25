package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.util.math.BlockPos;

public class SetWorldSpawnCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "setworldspawn";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 3) {
            if (var1.getWorld() == null) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            int var3 = 0;
            int var4 = getClampedInt(var1, var2[var3++], -30000000, 30000000);
            int var5 = getClampedInt(var1, var2[var3++], 0, 256);
            int var6 = getClampedInt(var1, var2[var3++], -30000000, 30000000);
            var1.getWorld().setSpawnPos(var4, var5, var6);
            method_2890(var1, "commands.setworldspawn.success", var4, var5, var6);
        } else {
            if (var2.length != 0) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            BlockPos var10 = getAsPlayer(var1).getPosition();
            var1.getWorld().setSpawnPos(var10.x, var10.y, var10.z);
            method_2890(var1, "commands.setworldspawn.success", var10.x, var10.y, var10.z);
        }
    }
}

