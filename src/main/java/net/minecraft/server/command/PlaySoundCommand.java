package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PlaySoundCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "playsound";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.playsound.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException(this.getUsage(var1));
        }

        int var3 = 0;
        String var4 = var2[var3++];
        ServerPlayerEntity var5 = parsePlayer(var1, var2[var3++]);
        Entity var6 = var1.asEntity();
        BlockPos var7 = var1.getCommandSourceBlockPos();
        Vec3d var8 = var6 != null ? new Vec3d(var6.x, var6.y, var6.z) : new Vec3d(var7.getX() + 0.5, var7.getY() + 0.5, var7.getZ() + 0.5);
        double var9 = var8.x;
        if (var2.length > var3) {
            var9 = parseCoordinate(var9, var2[var3++], true);
        }

        double var11 = var8.y;
        if (var2.length > var3) {
            var11 = parseCoordinate(var11, var2[var3++], 0, 0, false);
        }

        double var13 = var8.z;
        if (var2.length > var3) {
            var13 = parseCoordinate(var13, var2[var3++], true);
        }

        double var15 = 1.0;
        if (var2.length > var3) {
            var15 = parseDouble(var2[var3++], 0.0, Float.MAX_VALUE);
        }

        double var17 = 1.0;
        if (var2.length > var3) {
            var17 = parseDouble(var2[var3++], 0.0, 2.0);
        }

        double var19 = 0.0;
        if (var2.length > var3) {
            var19 = parseDouble(var2[var3], 0.0, 1.0);
        }

        double var21 = var15 > 1.0 ? var15 * 16.0 : 16.0;
        double var23 = var5.distanceTo(var9, var11, var13);
        if (var23 > var21) {
            if (var19 <= 0.0) {
                throw new CommandException("commands.playsound.playerTooFar", var5.getName());
            }

            double var25 = var9 - var5.x;
            double var27 = var11 - var5.y;
            double var29 = var13 - var5.z;
            double var31 = Math.sqrt(var25 * var25 + var27 * var27 + var29 * var29);
            if (var31 > 0.0) {
                var9 = var5.x + var25 / var31 * 2.0;
                var11 = var5.y + var27 / var31 * 2.0;
                var13 = var5.z + var29 / var31 * 2.0;
            }

            var15 = var19;
        }

        var5.networkHandler.sendPacket(new SoundEventS2CPacket(var4, var9, var11, var13, (float)var15, (float)var17));
        sendSuccess(var1, this, "commands.playsound.success", var4, var5.getName());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 1;
    }
}

