package net.minecraft.server.command;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket__Argument;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class TpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "tp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.tp.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        byte var3 = 0;
        Entity var4;
        if (var2.length != 2 && var2.length != 4 && var2.length != 6) {
            var4 = asPlayer(var1);
        } else {
            var4 = parseEntity(var1, var2[0]);
            var3 = 1;
        }

        if (var2.length == 1 || var2.length == 2) {
            Entity var17 = parseEntity(var1, var2[var2.length - 1]);
            if (var17.world != var4.world) {
                throw new CommandException("commands.tp.notSameDimension");
            }

            var4.startRiding(null);
            if (var4 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)var4).networkHandler.teleport(var17.x, var17.y, var17.z, var17.yaw, var17.pitch);
            } else {
                var4.setPositionAndAngles(var17.x, var17.y, var17.z, var17.yaw, var17.pitch);
            }

            sendSuccess(var1, this, "commands.tp.success", var4.getName(), var17.getName());
        } else {
            if (var2.length < var3 + 3) {
                throw new IncorrectUsageException("commands.tp.usage");
            }

            if (var4.world != null) {
                int var5 = var3;
                AbstractCommand__Coordinate var6 = parseTeleportCoordinate(var4.x, var2[var5++], true);
                AbstractCommand__Coordinate var7 = parseTeleportCoordinate(var4.y, var2[var5++], 0, 0, false);
                AbstractCommand__Coordinate var8 = parseTeleportCoordinate(var4.z, var2[var5++], true);
                AbstractCommand__Coordinate var9 = parseTeleportCoordinate(var4.yaw, var2.length > var5 ? var2[var5++] : "~", false);
                AbstractCommand__Coordinate var10 = parseTeleportCoordinate(var4.pitch, var2.length > var5 ? var2[var5] : "~", false);
                if (var4 instanceof ServerPlayerEntity) {
                    EnumSet var11 = EnumSet.noneOf(PlayerMoveS2CPacket__Argument.class);
                    if (var6.isRelative()) {
                        var11.add(PlayerMoveS2CPacket__Argument.X);
                    }

                    if (var7.isRelative()) {
                        var11.add(PlayerMoveS2CPacket__Argument.Y);
                    }

                    if (var8.isRelative()) {
                        var11.add(PlayerMoveS2CPacket__Argument.Z);
                    }

                    if (var10.isRelative()) {
                        var11.add(PlayerMoveS2CPacket__Argument.PITCH);
                    }

                    if (var9.isRelative()) {
                        var11.add(PlayerMoveS2CPacket__Argument.YAW);
                    }

                    float var12 = (float)var9.getInput();
                    if (!var9.isRelative()) {
                        var12 = MathHelper.wrapDegrees(var12);
                    }

                    float var13 = (float)var10.getInput();
                    if (!var10.isRelative()) {
                        var13 = MathHelper.wrapDegrees(var13);
                    }

                    if (var13 > 90.0F || var13 < -90.0F) {
                        var13 = MathHelper.wrapDegrees(180.0F - var13);
                        var12 = MathHelper.wrapDegrees(var12 + 180.0F);
                    }

                    var4.startRiding(null);
                    ((ServerPlayerEntity)var4).networkHandler.teleport(var6.getInput(), var7.getInput(), var8.getInput(), var12, var13, var11);
                    var4.setHeadYaw(var12);
                } else {
                    float var18 = (float)MathHelper.wrapDegrees(var9.getCoordinate());
                    float var19 = (float)MathHelper.wrapDegrees(var10.getCoordinate());
                    if (var19 > 90.0F || var19 < -90.0F) {
                        var19 = MathHelper.wrapDegrees(180.0F - var19);
                        var18 = MathHelper.wrapDegrees(var18 + 180.0F);
                    }

                    var4.setPositionAndAngles(var6.getCoordinate(), var7.getCoordinate(), var8.getCoordinate(), var18, var19);
                    var4.setHeadYaw(var18);
                }

                sendSuccess(var1, this, "commands.tp.success.coordinates", var4.getName(), var6.getCoordinate(), var7.getCoordinate(), var8.getCoordinate());
            }
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

