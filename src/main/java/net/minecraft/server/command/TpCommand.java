package net.minecraft.server.command;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket__Argument;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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

        Entity var3;
        if (var2.length != 2 && var2.length != 4) {
            var3 = asPlayer(var1);
        } else {
            var3 = parseEntity(var1, var2[0]);
        }

        if (var2.length != 3 && var2.length != 4) {
            if (var2.length == 1 || var2.length == 2) {
                Entity var12 = parseEntity(var1, var2[var2.length - 1]);
                if (var12.world != var3.world) {
                    sendSuccess(var1, "commands.tp.notSameDimension");
                    return;
                }

                var3.startRiding(null);
                if (var3 instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)var3).networkHandler.teleport(var12.x, var12.y, var12.z, var12.yaw, var12.pitch);
                } else {
                    var3.setPositionAndAngles(var12.x, var12.y, var12.z, var12.yaw, var12.pitch);
                }

                sendSuccess(var1, "commands.tp.success", var3.getName(), var12.getName());
            }
        } else if (var3.world != null) {
            int var4 = var2.length - 3;
            AbstractCommand__Coordinate var5 = parseTeleportCoordinate(var3.x, var2[var4++]);
            AbstractCommand__Coordinate var6 = parseTeleportCoordinate(var3.y, var2[var4++], 0, 0);
            AbstractCommand__Coordinate var7 = parseTeleportCoordinate(var3.z, var2[var4++]);
            if (var3 instanceof ServerPlayerEntity) {
                EnumSet var8 = EnumSet.noneOf(PlayerMoveS2CPacket__Argument.class);
                if (var5.isRelative()) {
                    var8.add(PlayerMoveS2CPacket__Argument.X);
                }

                if (var6.isRelative()) {
                    var8.add(PlayerMoveS2CPacket__Argument.Y);
                }

                if (var7.isRelative()) {
                    var8.add(PlayerMoveS2CPacket__Argument.Z);
                }

                var8.add(PlayerMoveS2CPacket__Argument.PITCH);
                var8.add(PlayerMoveS2CPacket__Argument.YAW);
                var3.startRiding(null);
                ((ServerPlayerEntity)var3).networkHandler.teleport(var5.getInput(), var6.getInput(), var7.getInput(), 0.0F, 0.0F, var8);
            } else {
                var3.setPositionAndAngles(var5.getCoordinate(), var6.getCoordinate(), var7.getCoordinate(), var3.yaw, var3.pitch);
            }

            sendSuccess(var1, "commands.tp.success.coordinates", var3.getName(), var5.getCoordinate(), var6.getCoordinate(), var7.getCoordinate());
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

