package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.ParticleArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;

public class ParticleCommand {
    private static final SimpleCommandExceptionType NOTHING_HAPPENED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.particle.failed")
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("particle")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("name", ParticleArgument.particle())
                        .executes(
                            commandContext -> addParticles(
                                commandContext.getSource(),
                                ParticleArgument.getParticle(commandContext, "name"),
                                commandContext.getSource().getPos(),
                                Vec3d.ZERO,
                                0.0F,
                                0,
                                false,
                                commandContext.getSource().getServer().getPlayerManager().getAll()
                            )
                        )
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .executes(
                                    commandContext -> addParticles(
                                        commandContext.getSource(),
                                        ParticleArgument.getParticle(commandContext, "name"),
                                        Vec3dArgument.getVec3d(commandContext, "pos"),
                                        Vec3d.ZERO,
                                        0.0F,
                                        0,
                                        false,
                                        commandContext.getSource().getServer().getPlayerManager().getAll()
                                    )
                                )
                                .then(
                                    CommandManager.argument("delta", Vec3dArgument.vec3d(false))
                                        .then(
                                            CommandManager.argument("speed", FloatArgumentType.floatArg(0.0F))
                                                .then(
                                                    CommandManager.argument("count", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> addParticles(
                                                                commandContext.getSource(),
                                                                ParticleArgument.getParticle(commandContext, "name"),
                                                                Vec3dArgument.getVec3d(commandContext, "pos"),
                                                                Vec3dArgument.getVec3d(commandContext, "delta"),
                                                                FloatArgumentType.getFloat(commandContext, "speed"),
                                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                                false,
                                                                commandContext.getSource().getServer().getPlayerManager().getAll()
                                                            )
                                                        )
                                                        .then(
                                                            CommandManager.literal("force")
                                                                .executes(
                                                                    commandContext -> addParticles(
                                                                        commandContext.getSource(),
                                                                        ParticleArgument.getParticle(commandContext, "name"),
                                                                        Vec3dArgument.getVec3d(commandContext, "pos"),
                                                                        Vec3dArgument.getVec3d(commandContext, "delta"),
                                                                        FloatArgumentType.getFloat(commandContext, "speed"),
                                                                        IntegerArgumentType.getInteger(commandContext, "count"),
                                                                        true,
                                                                        commandContext.getSource().getServer().getPlayerManager().getAll()
                                                                    )
                                                                )
                                                                .then(
                                                                    CommandManager.argument("viewers", EntityArgument.players())
                                                                        .executes(
                                                                            commandContext -> addParticles(
                                                                                commandContext.getSource(),
                                                                                ParticleArgument.getParticle(commandContext, "name"),
                                                                                Vec3dArgument.getVec3d(commandContext, "pos"),
                                                                                Vec3dArgument.getVec3d(commandContext, "delta"),
                                                                                FloatArgumentType.getFloat(commandContext, "speed"),
                                                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                                                true,
                                                                                EntityArgument.getPlayers(commandContext, "viewers")
                                                                            )
                                                                        )
                                                                )
                                                        )
                                                        .then(
                                                            CommandManager.literal("normal")
                                                                .executes(
                                                                    commandContext -> addParticles(
                                                                        commandContext.getSource(),
                                                                        ParticleArgument.getParticle(commandContext, "name"),
                                                                        Vec3dArgument.getVec3d(commandContext, "pos"),
                                                                        Vec3dArgument.getVec3d(commandContext, "delta"),
                                                                        FloatArgumentType.getFloat(commandContext, "speed"),
                                                                        IntegerArgumentType.getInteger(commandContext, "count"),
                                                                        false,
                                                                        commandContext.getSource().getServer().getPlayerManager().getAll()
                                                                    )
                                                                )
                                                                .then(
                                                                    CommandManager.argument("viewers", EntityArgument.players())
                                                                        .executes(
                                                                            commandContext -> addParticles(
                                                                                commandContext.getSource(),
                                                                                ParticleArgument.getParticle(commandContext, "name"),
                                                                                Vec3dArgument.getVec3d(commandContext, "pos"),
                                                                                Vec3dArgument.getVec3d(commandContext, "delta"),
                                                                                FloatArgumentType.getFloat(commandContext, "speed"),
                                                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                                                false,
                                                                                EntityArgument.getPlayers(commandContext, "viewers")
                                                                            )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int addParticles(
        CommandSourceStack commandSourceStack,
        ParticleOptions particleOptions,
        Vec3d vec3d,
        Vec3d vec3d2,
        float f,
        int i,
        boolean bl,
        Collection<ServerPlayerEntity> collection
    ) throws CommandSyntaxException {
        int j = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            if (commandSourceStack.getWorld()
                .addParticle(serverPlayerEntity, particleOptions, bl, vec3d.x, vec3d.y, vec3d.z, i, vec3d2.x, vec3d2.y, vec3d2.z, f)) {
                j++;
            }
        }

        if (j == 0) {
            throw NOTHING_HAPPENED_EXCEPTION.create();
        }

        commandSourceStack.sendSuccess(
            new TranslatableText(
                "commands.particle.success", Registry.PARTICLE_TYPE.getKey((ParticleType<? extends ParticleOptions>)particleOptions.getType()).toString()
            ),
            true
        );
        return j;
    }
}

