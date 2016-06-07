package net.minecraft.server.command;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TeleportCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "teleport";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.teleport.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 4) {
            throw new IncorrectUsageException("commands.teleport.usage");
        }

        Entity entity = parseEntity(minecraftServer, commandSource, strings[0]);
        if (entity.world != null) {
            int i = 4096;
            Vec3d vec3d = commandSource.getCommandSourcePos();
            int j = 1;
            AbstractCommand.Coordinate coordinate = parseTeleportCoordinate(vec3d.x, strings[j++], true);
            AbstractCommand.Coordinate coordinate2 = parseTeleportCoordinate(vec3d.y, strings[j++], -4096, 4096, false);
            AbstractCommand.Coordinate coordinate3 = parseTeleportCoordinate(vec3d.z, strings[j++], true);
            Entity entity2 = commandSource.asEntity() == null ? entity : commandSource.asEntity();
            AbstractCommand.Coordinate coordinate4 = parseTeleportCoordinate(
                strings.length > j ? entity2.yaw : entity.yaw, strings.length > j ? strings[j] : "~", false
            );
            AbstractCommand.Coordinate coordinate5 = parseTeleportCoordinate(
                strings.length > ++j ? entity2.pitch : entity.pitch, strings.length > j ? strings[j] : "~", false
            );
            teleport(entity, coordinate, coordinate2, coordinate3, coordinate4, coordinate5);
            sendSuccess(
                commandSource,
                this,
                "commands.teleport.success.coordinates",
                entity.getName(),
                coordinate.getCoordinate(),
                coordinate2.getCoordinate(),
                coordinate3.getCoordinate()
            );
        }
    }

    private static void teleport(
        Entity entity,
        AbstractCommand.Coordinate coordinate,
        AbstractCommand.Coordinate coordinate2,
        AbstractCommand.Coordinate coordinate3,
        AbstractCommand.Coordinate coordinate4,
        AbstractCommand.Coordinate coordinate5
    ) {
        if (entity instanceof ServerPlayerEntity) {
            Set<PlayerMoveS2CPacket.Argument> set = EnumSet.noneOf(PlayerMoveS2CPacket.Argument.class);
            float f = (float)coordinate4.getInput();
            if (coordinate4.isRelative()) {
                set.add(PlayerMoveS2CPacket.Argument.YAW);
            } else {
                f = MathHelper.wrapDegrees(f);
            }

            float g = (float)coordinate5.getInput();
            if (coordinate5.isRelative()) {
                set.add(PlayerMoveS2CPacket.Argument.PITCH);
            } else {
                g = MathHelper.wrapDegrees(g);
            }

            entity.stopRiding();
            ((ServerPlayerEntity)entity)
                .networkHandler
                .teleport(coordinate.getCoordinate(), coordinate2.getCoordinate(), coordinate3.getCoordinate(), f, g, set);
            entity.setHeadYaw(f);
        } else {
            float h = (float)MathHelper.wrapDegrees(coordinate4.getCoordinate());
            float i = (float)MathHelper.wrapDegrees(coordinate5.getCoordinate());
            i = MathHelper.clamp(i, -90.0F, 90.0F);
            entity.setPositionAndAngles(coordinate.getCoordinate(), coordinate2.getCoordinate(), coordinate3.getCoordinate(), h, i);
            entity.setHeadYaw(h);
        }

        if (!(entity instanceof LivingEntity) || !((LivingEntity)entity).isFallFlying()) {
            entity.velocityY = 0.0;
            entity.onGround = true;
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length > 1 && strings.length <= 4 ? suggestCoordinate(strings, 1, blockPos) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

