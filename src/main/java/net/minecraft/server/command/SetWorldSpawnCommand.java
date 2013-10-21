package net.minecraft.server.command;

import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.Vec3i;

public class SetWorldSpawnCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setworldspawn";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 3) {
            if (var1.getCommandSourceWorld() == null) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            int var3 = 0;
            int var4 = parseInt(var1, var2[var3++], -30000000, 30000000);
            int var5 = parseInt(var1, var2[var3++], 0, 256);
            int var6 = parseInt(var1, var2[var3++], -30000000, 30000000);
            var1.getCommandSourceWorld().setSpawnPoint(var4, var5, var6);
            sendSuccess(var1, "commands.setworldspawn.success", var4, var5, var6);
        } else {
            if (var2.length != 0) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            Vec3i var10 = asPlayer(var1).getCommandSourceBlockPos();
            var1.getCommandSourceWorld().setSpawnPoint(var10.x, var10.y, var10.z);
            sendSuccess(var1, "commands.setworldspawn.success", var10.x, var10.y, var10.z);
        }
    }
}

