package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class TeleportCommand {
    private static final SimpleCommandExceptionType INVALID_POSITION = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.teleport.invalidPosition")
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = dispatcher.register(
            Commands.literal("teleport")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("location", Vec3Argument.vec3())
                        .executes(
                            commandContext -> teleportToPos(
                                commandContext.getSource(),
                                Collections.singleton(commandContext.getSource().getEntityOrException()),
                                commandContext.getSource().getLevel(),
                                Vec3Argument.getCoordinates(commandContext, "location"),
                                WorldCoordinates.current(),
                                null
                            )
                        )
                )
                .then(
                    Commands.argument("destination", EntityArgument.entity())
                        .executes(
                            commandContext -> teleportToEntity(
                                commandContext.getSource(),
                                Collections.singleton(commandContext.getSource().getEntityOrException()),
                                EntityArgument.getEntity(commandContext, "destination")
                            )
                        )
                )
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .then(
                            Commands.argument("location", Vec3Argument.vec3())
                                .executes(
                                    commandContext -> teleportToPos(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        commandContext.getSource().getLevel(),
                                        Vec3Argument.getCoordinates(commandContext, "location"),
                                        null,
                                        null
                                    )
                                )
                                .then(
                                    Commands.argument("rotation", RotationArgument.rotation())
                                        .executes(
                                            commandContext -> teleportToPos(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                commandContext.getSource().getLevel(),
                                                Vec3Argument.getCoordinates(commandContext, "location"),
                                                RotationArgument.getRotation(commandContext, "rotation"),
                                                null
                                            )
                                        )
                                )
                                .then(
                                    Commands.literal("facing")
                                        .then(
                                            Commands.literal("entity")
                                                .then(
                                                    Commands.argument("facingEntity", EntityArgument.entity())
                                                        .executes(
                                                            commandContext -> teleportToPos(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntities(commandContext, "targets"),
                                                                commandContext.getSource().getLevel(),
                                                                Vec3Argument.getCoordinates(commandContext, "location"),
                                                                null,
                                                                new TeleportCommand.LookAt(
                                                                    EntityArgument.getEntity(commandContext, "facingEntity"), EntityAnchorArgument.Anchor.FEET
                                                                )
                                                            )
                                                        )
                                                        .then(
                                                            Commands.argument("facingAnchor", EntityAnchorArgument.anchor())
                                                                .executes(
                                                                    commandContext -> teleportToPos(
                                                                        commandContext.getSource(),
                                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                                        commandContext.getSource().getLevel(),
                                                                        Vec3Argument.getCoordinates(commandContext, "location"),
                                                                        null,
                                                                        new TeleportCommand.LookAt(
                                                                            EntityArgument.getEntity(commandContext, "facingEntity"),
                                                                            EntityAnchorArgument.getAnchor(commandContext, "facingAnchor")
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.argument("facingLocation", Vec3Argument.vec3())
                                                .executes(
                                                    commandContext -> teleportToPos(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        commandContext.getSource().getLevel(),
                                                        Vec3Argument.getCoordinates(commandContext, "location"),
                                                        null,
                                                        new TeleportCommand.LookAt(Vec3Argument.getVec3(commandContext, "facingLocation"))
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.argument("destination", EntityArgument.entity())
                                .executes(
                                    commandContext -> teleportToEntity(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        EntityArgument.getEntity(commandContext, "destination")
                                    )
                                )
                        )
                )
        );
        dispatcher.register(Commands.literal("tp").requires(commandSourceStack -> commandSourceStack.hasPermission(2)).redirect(literalCommandNode));
    }

    private static int teleportToEntity(CommandSourceStack source, Collection<? extends Entity> targets, Entity destination) throws CommandSyntaxException {
        for (Entity entity : targets) {
            performTeleport(
                source,
                entity,
                (ServerLevel)destination.level,
                destination.getX(),
                destination.getY(),
                destination.getZ(),
                EnumSet.noneOf(ClientboundPlayerPositionPacket.RelativeArgument.class),
                destination.getYRot(),
                destination.getXRot(),
                null
            );
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent("commands.teleport.success.entity.single", targets.iterator().next().getDisplayName(), destination.getDisplayName()),
                true
            );
        } else {
            source.sendSuccess(new TranslatableComponent("commands.teleport.success.entity.multiple", targets.size(), destination.getDisplayName()), true);
        }

        return targets.size();
    }

    private static int teleportToPos(
        CommandSourceStack source,
        Collection<? extends Entity> targets,
        ServerLevel level,
        Coordinates position,
        @Nullable Coordinates rotation,
        @Nullable TeleportCommand.LookAt facing
    ) throws CommandSyntaxException {
        Vec3 vec3 = position.getPosition(source);
        Vec2 vec2 = rotation == null ? null : rotation.getRotation(source);
        Set<ClientboundPlayerPositionPacket.RelativeArgument> set = EnumSet.noneOf(ClientboundPlayerPositionPacket.RelativeArgument.class);
        if (position.isXRelative()) {
            set.add(ClientboundPlayerPositionPacket.RelativeArgument.X);
        }

        if (position.isYRelative()) {
            set.add(ClientboundPlayerPositionPacket.RelativeArgument.Y);
        }

        if (position.isZRelative()) {
            set.add(ClientboundPlayerPositionPacket.RelativeArgument.Z);
        }

        if (rotation == null) {
            set.add(ClientboundPlayerPositionPacket.RelativeArgument.X_ROT);
            set.add(ClientboundPlayerPositionPacket.RelativeArgument.Y_ROT);
        } else {
            if (rotation.isXRelative()) {
                set.add(ClientboundPlayerPositionPacket.RelativeArgument.X_ROT);
            }

            if (rotation.isYRelative()) {
                set.add(ClientboundPlayerPositionPacket.RelativeArgument.Y_ROT);
            }
        }

        for (Entity entity : targets) {
            if (rotation == null) {
                performTeleport(source, entity, level, vec3.x, vec3.y, vec3.z, set, entity.getYRot(), entity.getXRot(), facing);
            } else {
                performTeleport(source, entity, level, vec3.x, vec3.y, vec3.z, set, vec2.y, vec2.x, facing);
            }
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.teleport.success.location.single",
                    targets.iterator().next().getDisplayName(),
                    formatDouble(vec3.x),
                    formatDouble(vec3.y),
                    formatDouble(vec3.z)
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.teleport.success.location.multiple", targets.size(), formatDouble(vec3.x), formatDouble(vec3.y), formatDouble(vec3.z)
                ),
                true
            );
        }

        return targets.size();
    }

    private static String formatDouble(double d) {
        return String.format(Locale.ROOT, "%f", d);
    }

    private static void performTeleport(
        CommandSourceStack source,
        Entity entity,
        ServerLevel level,
        double x,
        double y,
        double z,
        Set<ClientboundPlayerPositionPacket.RelativeArgument> relativeList,
        float yaw,
        float pitch,
        @Nullable TeleportCommand.LookAt facing
    ) throws CommandSyntaxException {
        BlockPos blockPos = new BlockPos(x, y, z);
        if (!Level.isInSpawnableBounds(blockPos)) {
            throw INVALID_POSITION.create();
        }

        float f = Mth.wrapDegrees(yaw);
        float g = Mth.wrapDegrees(pitch);
        if (entity instanceof ServerPlayer) {
            ChunkPos chunkPos = new ChunkPos(new BlockPos(x, y, z));
            level.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkPos, 1, entity.getId());
            entity.stopRiding();
            if (((ServerPlayer)entity).isSleeping()) {
                ((ServerPlayer)entity).stopSleepInBed(true, true);
            }

            if (level == entity.level) {
                ((ServerPlayer)entity).connection.teleport(x, y, z, f, g, relativeList);
            } else {
                ((ServerPlayer)entity).teleportTo(level, x, y, z, f, g);
            }

            entity.setYHeadRot(f);
        } else {
            float h = Mth.clamp(g, -90.0F, 90.0F);
            if (level == entity.level) {
                entity.moveTo(x, y, z, f, h);
                entity.setYHeadRot(f);
            } else {
                entity.unRide();
                Entity entity2 = entity;
                entity = entity2.getType().create(level);
                if (entity == null) {
                    return;
                }

                entity.restoreFrom(entity2);
                entity.moveTo(x, y, z, f, h);
                entity.setYHeadRot(f);
                entity2.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);
                level.addDuringTeleport(entity);
            }
        }

        if (facing != null) {
            facing.perform(source, entity);
        }

        if (!(entity instanceof LivingEntity) || !((LivingEntity)entity).isFallFlying()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            entity.setOnGround(true);
        }

        if (entity instanceof PathfinderMob) {
            ((PathfinderMob)entity).getNavigation().stop();
        }
    }

    static class LookAt {
        private final Vec3 position;
        private final Entity entity;
        private final EntityAnchorArgument.Anchor anchor;

        public LookAt(Entity entity, EntityAnchorArgument.Anchor anchor) {
            this.entity = entity;
            this.anchor = anchor;
            this.position = anchor.apply(entity);
        }

        public LookAt(Vec3 position) {
            this.entity = null;
            this.position = position;
            this.anchor = null;
        }

        public void perform(CommandSourceStack source, Entity entity) {
            if (this.entity != null) {
                if (entity instanceof ServerPlayer) {
                    ((ServerPlayer)entity).lookAt(source.getAnchor(), this.entity, this.anchor);
                } else {
                    entity.lookAt(source.getAnchor(), this.position);
                }
            } else {
                entity.lookAt(source.getAnchor(), this.position);
            }
        }
    }
}

