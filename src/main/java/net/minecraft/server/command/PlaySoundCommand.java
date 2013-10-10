package net.minecraft.server.command;

import net.minecraft.client.sound.SoundCategory;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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
        double var6 = var5.getCommandSourceBlockPos().x;
        double var8 = var5.getCommandSourceBlockPos().y;
        double var10 = var5.getCommandSourceBlockPos().z;
        double var12 = 1.0;
        double var14 = 1.0;
        double var16 = 0.0;
        if (var2.length > var3) {
            var6 = parseCoordinate(var1, var6, var2[var3++]);
        }

        if (var2.length > var3) {
            var8 = parseCoordinate(var1, var8, var2[var3++], 0, 0);
        }

        if (var2.length > var3) {
            var10 = parseCoordinate(var1, var10, var2[var3++]);
        }

        if (var2.length > var3) {
            var12 = parseDouble(var1, var2[var3++], 0.0, Float.MAX_VALUE);
        }

        if (var2.length > var3) {
            var14 = parseDouble(var1, var2[var3++], 0.0, 2.0);
        }

        if (var2.length > var3) {
            var16 = parseDouble(var1, var2[var3++], 0.0, 1.0);
        }

        double var18 = var12 > 1.0 ? var12 * 16.0 : 16.0;
        double var20 = var5.distanceTo(var6, var8, var10);
        if (var20 > var18) {
            if (!(var16 > 0.0)) {
                throw new CommandException("commands.playsound.playerTooFar", var5.getName());
            }

            double var22 = var6 - var5.x;
            double var24 = var8 - var5.y;
            double var26 = var10 - var5.z;
            double var28 = Math.sqrt(var22 * var22 + var24 * var24 + var26 * var26);
            double var30 = var5.x;
            double var32 = var5.y;
            double var34 = var5.z;
            if (var28 > 0.0) {
                var30 += var22 / var28 * 2.0;
                var32 += var24 / var28 * 2.0;
                var34 += var26 / var28 * 2.0;
            }

            var5.networkHandler.sendPacket(new SoundEventS2CPacket(var4, var30, var32, var34, (float)var16, (float)var14, SoundCategory.MOBS));
        } else {
            var5.networkHandler.sendPacket(new SoundEventS2CPacket(var4, var6, var8, var10, (float)var12, (float)var14, SoundCategory.MOBS));
        }

        sendSuccess(var1, "commands.playsound.success", var4, var5.getName());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 1;
    }
}

