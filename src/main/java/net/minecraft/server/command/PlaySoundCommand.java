package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.server.MinecraftServer;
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
        Vec3d var6 = var1.getCommandSourcePos();
        double var7 = var6.x;
        if (var2.length > var3) {
            var7 = parseCoordinate(var7, var2[var3++], true);
        }

        double var9 = var6.y;
        if (var2.length > var3) {
            var9 = parseCoordinate(var9, var2[var3++], 0, 0, false);
        }

        double var11 = var6.z;
        if (var2.length > var3) {
            var11 = parseCoordinate(var11, var2[var3++], true);
        }

        double var13 = 1.0;
        if (var2.length > var3) {
            var13 = parseDouble(var2[var3++], 0.0, Float.MAX_VALUE);
        }

        double var15 = 1.0;
        if (var2.length > var3) {
            var15 = parseDouble(var2[var3++], 0.0, 2.0);
        }

        double var17 = 0.0;
        if (var2.length > var3) {
            var17 = parseDouble(var2[var3], 0.0, 1.0);
        }

        double var19 = var13 > 1.0 ? var13 * 16.0 : 16.0;
        double var21 = var5.distanceTo(var7, var9, var11);
        if (var21 > var19) {
            if (var17 <= 0.0) {
                throw new CommandException("commands.playsound.playerTooFar", var5.getName());
            }

            double var23 = var7 - var5.x;
            double var25 = var9 - var5.y;
            double var27 = var11 - var5.z;
            double var29 = Math.sqrt(var23 * var23 + var25 * var25 + var27 * var27);
            if (var29 > 0.0) {
                var7 = var5.x + var23 / var29 * 2.0;
                var9 = var5.y + var25 / var29 * 2.0;
                var11 = var5.z + var27 / var29 * 2.0;
            }

            var13 = var17;
        }

        var5.networkHandler.sendPacket(new SoundEventS2CPacket(var4, var7, var9, var11, (float)var13, (float)var15));
        sendSuccess(var1, this, "commands.playsound.success", var4, var5.getName());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 2) {
            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
        } else {
            return var2.length > 2 && var2.length <= 5 ? suggestCoordinate(var2, 2, var3) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 1;
    }
}

