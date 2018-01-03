package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.command.argument.Coordinates;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.GlobalCoordinates;
import net.minecraft.command.argument.RotationArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class TeleportCommand {
    private static final SimpleCommandExceptionType f_43620879 = new SimpleCommandExceptionType(
        "commands.teleport.transdimensional", "Cannot teleport between worlds"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register(
            CommandManager.literal("teleport")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.entities())
                        .then(
                            CommandManager.argument("location", Vec3dArgument.vec3d())
                                .executes(
                                    commandContext -> teleport(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        commandContext.getSource().getWorld(),
                                        Vec3dArgument.getCoordinates(commandContext, "location"),
                                        null,
                                        null
                                    )
                                )
                                .then(
                                    CommandManager.argument("rotation", RotationArgument.rotation())
                                        .executes(
                                            commandContext -> teleport(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                commandContext.getSource().getWorld(),
                                                Vec3dArgument.getCoordinates(commandContext, "location"),
                                                RotationArgument.getRotation(commandContext, "rotation"),
                                                null
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("facing")
                                        .then(
                                            CommandManager.argument("facingEntity", EntityArgument.entity())
                                                .executes(
                                                    commandContext -> teleport(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        commandContext.getSource().getWorld(),
                                                        Vec3dArgument.getCoordinates(commandContext, "location"),
                                                        null,
                                                        new TeleportCommand.LookAt(EntityArgument.getEntity(commandContext, "facingEntity"))
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.argument("facingLocation", Vec3dArgument.vec3d())
                                                .executes(
                                                    commandContext -> teleport(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        commandContext.getSource().getWorld(),
                                                        Vec3dArgument.getCoordinates(commandContext, "location"),
                                                        null,
                                                        new TeleportCommand.LookAt(Vec3dArgument.getVec3d(commandContext, "facingLocation"))
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.argument("destination", EntityArgument.entity())
                                .executes(
                                    commandContext -> teleport(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        EntityArgument.getEntity(commandContext, "destination"),
                                        null
                                    )
                                )
                                .then(
                                    CommandManager.literal("facing")
                                        .then(
                                            CommandManager.argument("facingEntity", EntityArgument.entity())
                                                .executes(
                                                    commandContext -> teleport(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        EntityArgument.getEntity(commandContext, "destination"),
                                                        new TeleportCommand.LookAt(EntityArgument.getEntity(commandContext, "facingEntity"))
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.argument("facingLocation", Vec3dArgument.vec3d())
                                                .executes(
                                                    commandContext -> teleport(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        EntityArgument.getEntity(commandContext, "destination"),
                                                        new TeleportCommand.LookAt(Vec3dArgument.getVec3d(commandContext, "facingLocation"))
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.argument("location", Vec3dArgument.vec3d())
                        .executes(
                            commandContext -> teleport(
                                commandContext.getSource(),
                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                commandContext.getSource().getWorld(),
                                Vec3dArgument.getCoordinates(commandContext, "location"),
                                GlobalCoordinates.self(),
                                null
                            )
                        )
                        .then(
                            CommandManager.argument("rotation", RotationArgument.rotation())
                                .executes(
                                    commandContext -> teleport(
                                        commandContext.getSource(),
                                        Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                        commandContext.getSource().getWorld(),
                                        Vec3dArgument.getCoordinates(commandContext, "location"),
                                        RotationArgument.getRotation(commandContext, "rotation"),
                                        null
                                    )
                                )
                        )
                        .then(
                            CommandManager.literal("facing")
                                .then(
                                    CommandManager.argument("facingEntity", EntityArgument.entity())
                                        .executes(
                                            commandContext -> teleport(
                                                commandContext.getSource(),
                                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                                commandContext.getSource().getWorld(),
                                                Vec3dArgument.getCoordinates(commandContext, "location"),
                                                GlobalCoordinates.self(),
                                                new TeleportCommand.LookAt(EntityArgument.getEntity(commandContext, "facingEntity"))
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.argument("facingLocation", Vec3dArgument.vec3d())
                                        .executes(
                                            commandContext -> teleport(
                                                commandContext.getSource(),
                                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                                commandContext.getSource().getWorld(),
                                                Vec3dArgument.getCoordinates(commandContext, "location"),
                                                GlobalCoordinates.self(),
                                                new TeleportCommand.LookAt(Vec3dArgument.getVec3d(commandContext, "facingLocation"))
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.argument("destination", EntityArgument.entity())
                        .executes(
                            commandContext -> teleport(
                                commandContext.getSource(),
                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                EntityArgument.getEntity(commandContext, "destination"),
                                null
                            )
                        )
                        .then(
                            CommandManager.literal("facing")
                                .then(
                                    CommandManager.argument("facingEntity", EntityArgument.entity())
                                        .executes(
                                            commandContext -> teleport(
                                                commandContext.getSource(),
                                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                                EntityArgument.getEntity(commandContext, "destination"),
                                                new TeleportCommand.LookAt(EntityArgument.getEntity(commandContext, "facingEntity"))
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.argument("facingLocation", Vec3dArgument.vec3d())
                                        .executes(
                                            commandContext -> teleport(
                                                commandContext.getSource(),
                                                Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                                EntityArgument.getEntity(commandContext, "destination"),
                                                new TeleportCommand.LookAt(Vec3dArgument.getVec3d(commandContext, "facingLocation"))
                                            )
                                        )
                                )
                        )
                )
        );
        commandDispatcher.register(
            CommandManager.literal("tp").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).redirect(literalCommandNode)
        );
    }

    private static int teleport(
        CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, Entity entity, @Nullable TeleportCommand.LookAt lookAt
    ) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity2 : collection) {
            if (entity2.world == entity.world) {
                teleport(entity2, entity.x, entity.y, entity.z, EnumSet.noneOf(PlayerMoveS2CPacket.Argument.class), entity.yaw, entity.pitch, lookAt);
                i++;
            }
        }

        if (i == 0) {
            throw f_43620879.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.teleport.success.entity.single", collection.iterator().next().getDisplayName(), entity.getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.teleport.success.entity.multiple", collection.size(), entity.getDisplayName()), true);
        }

        return i;
    }

    private static int teleport(
        CommandSourceStack commandSourceStack,
        Collection<? extends Entity> collection,
        ServerWorld serverWorld,
        Coordinates coordinates,
        @Nullable Coordinates coordinates2,
        @Nullable TeleportCommand.LookAt lookAt
    ) throws CommandSyntaxException {
        int i = 0;
        Vec3d vec3d = coordinates.getPosition(commandSourceStack);
        Vec2f vec2f = coordinates2 == null ? null : coordinates2.getRotation(commandSourceStack);
        Set<PlayerMoveS2CPacket.Argument> set = EnumSet.noneOf(PlayerMoveS2CPacket.Argument.class);
        if (coordinates.isXRelative()) {
            set.add(PlayerMoveS2CPacket.Argument.X);
        }

        if (coordinates.isYRelative()) {
            set.add(PlayerMoveS2CPacket.Argument.Y);
        }

        if (coordinates.isZRelative()) {
            set.add(PlayerMoveS2CPacket.Argument.Z);
        }

        if (coordinates2 == null) {
            set.add(PlayerMoveS2CPacket.Argument.PITCH);
            set.add(PlayerMoveS2CPacket.Argument.YAW);
        } else {
            if (coordinates2.isXRelative()) {
                set.add(PlayerMoveS2CPacket.Argument.PITCH);
            }

            if (coordinates2.isYRelative()) {
                set.add(PlayerMoveS2CPacket.Argument.YAW);
            }
        }

        for (Entity entity : collection) {
            if (entity.world == serverWorld) {
                if (coordinates2 == null) {
                    teleport(entity, vec3d.x, vec3d.y, vec3d.z, set, entity.yaw, entity.pitch, lookAt);
                } else {
                    teleport(entity, vec3d.x, vec3d.y, vec3d.z, set, vec2f.y, vec2f.x, lookAt);
                }

                i++;
            }
        }

        if (i == 0) {
            throw f_43620879.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.teleport.success.location.single", collection.iterator().next().getDisplayName(), vec3d.x, vec3d.y, vec3d.z),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.teleport.success.location.multiple", collection.size(), vec3d.x, vec3d.y, vec3d.z), true
            );
        }

        return i;
    }

    private static void teleport(
        Entity entity, double d, double e, double f, Set<PlayerMoveS2CPacket.Argument> set, float g, float h, @Nullable TeleportCommand.LookAt lookAt
    ) {
        if (entity instanceof ServerPlayerEntity) {
            entity.stopRiding();
            ((ServerPlayerEntity)entity).networkHandler.teleport(d, e, f, g, h, set);
            entity.setHeadYaw(g);
        } else {
            float i = MathHelper.wrapDegrees(g);
            float j = MathHelper.wrapDegrees(h);
            j = MathHelper.clamp(j, -90.0F, 90.0F);
            entity.setPositionAndAngles(d, e, f, i, j);
            entity.setHeadYaw(i);
        }

        if (lookAt != null) {
            lookAt.perform(entity);
        }

        if (!(entity instanceof LivingEntity) || !((LivingEntity)entity).isFallFlying()) {
            entity.velocityY = 0.0;
            entity.onGround = true;
        }
    }

    static class LookAt {
        private final Vec3d pos;
        private final Entity entity;

        public LookAt(Entity entity) {
            this.entity = entity;
            this.pos = new Vec3d(entity.x, entity.y + entity.getEyeHeight(), entity.z);
        }

        public LookAt(Vec3d vec3d) {
            this.entity = null;
            this.pos = vec3d;
        }

        public void perform(Entity entity) {
            if (this.entity != null) {
                if (entity instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)entity).lookAtEntity(this.entity);
                } else {
                    entity.lookAt(this.pos);
                }
            } else {
                entity.lookAt(this.pos);
            }
        }
    }
}

