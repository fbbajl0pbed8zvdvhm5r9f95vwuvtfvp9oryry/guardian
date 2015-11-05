package net.minecraft.server.command;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.tp.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        int i = 0;
        Entity entity2;
        if (strings.length != 2 && strings.length != 4 && strings.length != 6) {
            entity2 = asPlayer(commandSource);
        } else {
            entity2 = parseEntity(minecraftServer, commandSource, strings[0]);
            i = 1;
        }

        if (strings.length == 1 || strings.length == 2) {
            Entity entity3 = parseEntity(minecraftServer, commandSource, strings[strings.length - 1]);
            if (entity3.world != entity2.world) {
                throw new CommandException("commands.tp.notSameDimension");
            }

            entity2.stopRiding();
            if (entity2 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)entity2).networkHandler.teleport(entity3.x, entity3.y, entity3.z, entity3.yaw, entity3.pitch);
            } else {
                entity2.setPositionAndAngles(entity3.x, entity3.y, entity3.z, entity3.yaw, entity3.pitch);
            }

            sendSuccess(commandSource, this, "commands.tp.success", entity2.getName(), entity3.getName());
        } else {
            if (strings.length < i + 3) {
                throw new IncorrectUsageException("commands.tp.usage");
            }

            if (entity2.world != null) {
                int j = i;
                AbstractCommand.Coordinate coordinate = parseTeleportCoordinate(entity2.x, strings[j++], true);
                AbstractCommand.Coordinate coordinate2 = parseTeleportCoordinate(entity2.y, strings[j++], 0, 0, false);
                AbstractCommand.Coordinate coordinate3 = parseTeleportCoordinate(entity2.z, strings[j++], true);
                AbstractCommand.Coordinate coordinate4 = parseTeleportCoordinate(entity2.yaw, strings.length > j ? strings[j++] : "~", false);
                AbstractCommand.Coordinate coordinate5 = parseTeleportCoordinate(entity2.pitch, strings.length > j ? strings[j] : "~", false);
                if (entity2 instanceof ServerPlayerEntity) {
                    Set<PlayerMoveS2CPacket.Argument> set = EnumSet.noneOf(PlayerMoveS2CPacket.Argument.class);
                    if (coordinate.isRelative()) {
                        set.add(PlayerMoveS2CPacket.Argument.X);
                    }

                    if (coordinate2.isRelative()) {
                        set.add(PlayerMoveS2CPacket.Argument.Y);
                    }

                    if (coordinate3.isRelative()) {
                        set.add(PlayerMoveS2CPacket.Argument.Z);
                    }

                    if (coordinate5.isRelative()) {
                        set.add(PlayerMoveS2CPacket.Argument.PITCH);
                    }

                    if (coordinate4.isRelative()) {
                        set.add(PlayerMoveS2CPacket.Argument.YAW);
                    }

                    float f = (float)coordinate4.getInput();
                    if (!coordinate4.isRelative()) {
                        f = MathHelper.wrapDegrees(f);
                    }

                    float g = (float)coordinate5.getInput();
                    if (!coordinate5.isRelative()) {
                        g = MathHelper.wrapDegrees(g);
                    }

                    if (g > 90.0F || g < -90.0F) {
                        g = MathHelper.wrapDegrees(180.0F - g);
                        f = MathHelper.wrapDegrees(f + 180.0F);
                    }

                    entity2.stopRiding();
                    ((ServerPlayerEntity)entity2).networkHandler.teleport(coordinate.getInput(), coordinate2.getInput(), coordinate3.getInput(), f, g, set);
                    entity2.setHeadYaw(f);
                } else {
                    float h = (float)MathHelper.wrapDegrees(coordinate4.getCoordinate());
                    float k = (float)MathHelper.wrapDegrees(coordinate5.getCoordinate());
                    if (k > 90.0F || k < -90.0F) {
                        k = MathHelper.wrapDegrees(180.0F - k);
                        h = MathHelper.wrapDegrees(h + 180.0F);
                    }

                    entity2.setPositionAndAngles(coordinate.getCoordinate(), coordinate2.getCoordinate(), coordinate3.getCoordinate(), h, k);
                    entity2.setHeadYaw(h);
                }

                sendSuccess(
                    commandSource,
                    this,
                    "commands.tp.success.coordinates",
                    entity2.getName(),
                    coordinate.getCoordinate(),
                    coordinate2.getCoordinate(),
                    coordinate3.getCoordinate()
                );
            }
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length != 1 && strings.length != 2 ? Collections.emptyList() : suggestMatching(strings, minecraftServer.getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

