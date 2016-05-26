package net.minecraft.server.command;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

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
                int k = 4096;
                Vec3d vec3d = commandSource.getCommandSourcePos();
                Entity entity4 = commandSource.asEntity();
                float f = entity4 != null ? entity4.yaw : entity2.yaw;
                float g = entity4 != null ? entity4.pitch : entity2.pitch;
                AbstractCommand.Coordinate coordinate = parseTeleportCoordinate(vec3d.x, strings[j++], true);
                AbstractCommand.Coordinate coordinate2 = parseTeleportCoordinate(vec3d.y, strings[j++], -4096, 4096, false);
                AbstractCommand.Coordinate coordinate3 = parseTeleportCoordinate(vec3d.z, strings[j++], true);
                AbstractCommand.Coordinate coordinate4 = parseTeleportCoordinate(f, strings.length > j ? strings[j++] : "~", false);
                AbstractCommand.Coordinate coordinate5 = parseTeleportCoordinate(g, strings.length > j ? strings[j] : "~", false);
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

                    float h = (float)coordinate4.getInput();
                    if (!coordinate4.isRelative()) {
                        h = MathHelper.wrapDegrees(h);
                    }

                    float l = (float)coordinate5.getInput();
                    if (!coordinate5.isRelative()) {
                        l = MathHelper.wrapDegrees(l);
                    }

                    entity2.stopRiding();
                    ((ServerPlayerEntity)entity2).networkHandler.teleport(coordinate.getInput(), coordinate2.getInput(), coordinate3.getInput(), h, l, set);
                    entity2.setHeadYaw(h);
                } else {
                    float m = (float)MathHelper.wrapDegrees(coordinate4.getCoordinate());
                    float n = (float)MathHelper.wrapDegrees(coordinate5.getCoordinate());
                    n = MathHelper.clamp(n, -90.0F, 90.0F);
                    entity2.setPositionAndAngles(coordinate.getCoordinate(), coordinate2.getCoordinate(), coordinate3.getCoordinate(), m, n);
                    entity2.setHeadYaw(m);
                }

                if (entity2 != entity4) {
                    entity2.velocityY = 0.0;
                    entity2.onGround = true;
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
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length != 1 && strings.length != 2 ? Collections.emptyList() : suggestMatching(strings, minecraftServer.getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

