package net.minecraft.server.command;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket__Argument;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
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

        byte var4 = 0;
        Entity var3;
        if (var2.length != 2 && var2.length != 4 && var2.length != 6) {
            var3 = asPlayer(var1);
        } else {
            var3 = parseEntity(var1, var2[0]);
            var4 = 1;
        }

        if (var2.length >= 3) {
            if (var3.world != null) {
                int var5 = var4;
                AbstractCommand__Coordinate var6 = parseTeleportCoordinate(var3.x, var2[var5++], true);
                AbstractCommand__Coordinate var7 = parseTeleportCoordinate(var3.y, var2[var5++], 0, 0, false);
                AbstractCommand__Coordinate var8 = parseTeleportCoordinate(var3.z, var2[var5++], true);
                AbstractCommand__Coordinate var9 = parseTeleportCoordinate(var3.yaw, var2.length > var5 ? var2[var5++] : "~", false);
                AbstractCommand__Coordinate var10 = parseTeleportCoordinate(var3.pitch, var2.length > var5 ? var2[var5++] : "~", false);
                if (var3 instanceof ServerPlayerEntity) {
                    EnumSet var19 = EnumSet.noneOf(PlayerMoveS2CPacket__Argument.class);
                    if (var6.isRelative()) {
                        var19.add(PlayerMoveS2CPacket__Argument.X);
                    }

                    if (var7.isRelative()) {
                        var19.add(PlayerMoveS2CPacket__Argument.Y);
                    }

                    if (var8.isRelative()) {
                        var19.add(PlayerMoveS2CPacket__Argument.Z);
                    }

                    if (var10.isRelative()) {
                        var19.add(PlayerMoveS2CPacket__Argument.PITCH);
                    }

                    if (var9.isRelative()) {
                        var19.add(PlayerMoveS2CPacket__Argument.YAW);
                    }

                    float var20 = (float)var9.getInput();
                    if (!var9.isRelative()) {
                        var20 = MathHelper.wrapDegrees(var20);
                    }

                    float var13 = (float)var10.getInput();
                    if (!var10.isRelative()) {
                        var13 = MathHelper.wrapDegrees(var13);
                    }

                    if (var13 > 90.0F || var13 < -90.0F) {
                        var13 = MathHelper.wrapDegrees(180.0F - var13);
                        var20 = MathHelper.wrapDegrees(var20 + 180.0F);
                    }

                    var3.startRiding(null);
                    ((ServerPlayerEntity)var3).networkHandler.teleport(var6.getInput(), var7.getInput(), var8.getInput(), var20, var13, var19);
                } else {
                    float var11 = (float)MathHelper.wrapDegrees(var9.getCoordinate());
                    float var12 = (float)MathHelper.wrapDegrees(var10.getCoordinate());
                    if (var12 > 90.0F || var12 < -90.0F) {
                        var12 = MathHelper.wrapDegrees(180.0F - var12);
                        var11 = MathHelper.wrapDegrees(var11 + 180.0F);
                    }

                    var3.setPositionAndAngles(var6.getCoordinate(), var7.getCoordinate(), var8.getCoordinate(), var11, var12);
                }

                sendSuccess(var1, this, "commands.tp.success.coordinates", var3.getName(), var6.getCoordinate(), var7.getCoordinate(), var8.getCoordinate());
            }
        } else if (var2.length == 1 || var2.length == 2) {
            Entity var18 = parseEntity(var1, var2[var2.length - 1]);
            if (var18.world != var3.world) {
                sendSuccess(var1, this, "commands.tp.notSameDimension");
                return;
            }

            var3.startRiding(null);
            if (var3 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)var3).networkHandler.teleport(var18.x, var18.y, var18.z, var18.yaw, var18.pitch);
            } else {
                var3.setPositionAndAngles(var18.x, var18.y, var18.z, var18.yaw, var18.pitch);
            }

            sendSuccess(var1, this, "commands.tp.success", var3.getName(), var18.getName());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

