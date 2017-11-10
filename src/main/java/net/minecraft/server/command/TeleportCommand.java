package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.RotationArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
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
                                        Vec3dArgument.getVec3d(commandContext, "location"),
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
                                                Vec3dArgument.getVec3d(commandContext, "location"),
                                                RotationArgument.getRotation(commandContext, "rotation")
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
                                        EntityArgument.getEntity(commandContext, "destination")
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
                                Vec3dArgument.getVec3d(commandContext, "location"),
                                commandContext.getSource().getPlayerOrThrow().getRotation()
                            )
                        )
                        .then(
                            CommandManager.argument("rotation", RotationArgument.rotation())
                                .executes(
                                    commandContext -> teleport(
                                        commandContext.getSource(),
                                        Collections.singleton(commandContext.getSource().getEntityOrThrow()),
                                        commandContext.getSource().getWorld(),
                                        Vec3dArgument.getVec3d(commandContext, "destination"),
                                        RotationArgument.getRotation(commandContext, "rotation")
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
                                EntityArgument.getEntity(commandContext, "destination")
                            )
                        )
                )
        );
        commandDispatcher.register(
            CommandManager.literal("tp").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).redirect(literalCommandNode)
        );
    }

    private static int teleport(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, Entity entity) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity2 : collection) {
            if (entity2.world == entity.world) {
                teleport(entity2, entity.x, entity.y, entity.z, entity.yaw, entity.pitch);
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
        CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, ServerWorld serverWorld, Vec3d vec3d, @Nullable Vec2f vec2f
    ) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity : collection) {
            if (entity.world == serverWorld) {
                if (vec2f == null) {
                    teleport(entity, vec3d.x, vec3d.y, vec3d.z, entity.yaw, entity.pitch);
                } else {
                    teleport(entity, vec3d.x, vec3d.y, vec3d.z, vec2f.y, vec2f.x);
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

    private static void teleport(Entity entity, double d, double e, double f, float g, float h) {
        if (entity instanceof ServerPlayerEntity) {
            entity.stopRiding();
            ((ServerPlayerEntity)entity).networkHandler.teleport(d, e, f, g, h);
            entity.setHeadYaw(g);
        } else {
            float i = MathHelper.wrapDegrees(g);
            float j = MathHelper.wrapDegrees(h);
            j = MathHelper.clamp(j, -90.0F, 90.0F);
            entity.setPositionAndAngles(d, e, f, i, j);
            entity.setHeadYaw(i);
        }

        if (!(entity instanceof LivingEntity) || !((LivingEntity)entity).isFallFlying()) {
            entity.velocityY = 0.0;
            entity.onGround = true;
        }
    }
}

