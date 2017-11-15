package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.network.packet.s2c.play.CustomSoundEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PlaySoundCommand {
    private static final SimpleCommandExceptionType TOO_FAR_AWAY_EXCEPTION = new SimpleCommandExceptionType(
        "commands.playsound.failed", "The sound is too far away to be heard."
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, Identifier> requiredArgumentBuilder = CommandManager.argument("sound", IdentifierArgument.identifier())
            .suggests(SuggestionProviders.AVAILABLE_SOUNDS);

        for (SoundCategory soundCategory : SoundCategory.values()) {
            requiredArgumentBuilder.then(forCategory(soundCategory));
        }

        commandDispatcher.register(
            CommandManager.literal("playsound").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).then(requiredArgumentBuilder)
        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> forCategory(SoundCategory soundCategory) {
        return CommandManager.literal(soundCategory.getName())
            .then(
                CommandManager.argument("targets", EntityArgument.players())
                    .executes(
                        commandContext -> playSound(
                            commandContext.getSource(),
                            EntityArgument.getPlayers(commandContext, "targets"),
                            IdentifierArgument.getId(commandContext, "sound"),
                            soundCategory,
                            commandContext.getSource().getPos(),
                            1.0F,
                            1.0F,
                            0.0F
                        )
                    )
                    .then(
                        CommandManager.argument("pos", Vec3dArgument.vec3d())
                            .executes(
                                commandContext -> playSound(
                                    commandContext.getSource(),
                                    EntityArgument.getPlayers(commandContext, "targets"),
                                    IdentifierArgument.getId(commandContext, "sound"),
                                    soundCategory,
                                    Vec3dArgument.getVec3d(commandContext, "pos"),
                                    1.0F,
                                    1.0F,
                                    0.0F
                                )
                            )
                            .then(
                                CommandManager.argument("volume", FloatArgumentType.floatArg(0.0F))
                                    .executes(
                                        commandContext -> playSound(
                                            commandContext.getSource(),
                                            EntityArgument.getPlayers(commandContext, "targets"),
                                            IdentifierArgument.getId(commandContext, "sound"),
                                            soundCategory,
                                            Vec3dArgument.getVec3d(commandContext, "pos"),
                                            commandContext.getArgument("volume", Float.class),
                                            1.0F,
                                            0.0F
                                        )
                                    )
                                    .then(
                                        CommandManager.argument("pitch", FloatArgumentType.floatArg(0.0F, 2.0F))
                                            .executes(
                                                commandContext -> playSound(
                                                    commandContext.getSource(),
                                                    EntityArgument.getPlayers(commandContext, "targets"),
                                                    IdentifierArgument.getId(commandContext, "sound"),
                                                    soundCategory,
                                                    Vec3dArgument.getVec3d(commandContext, "pos"),
                                                    commandContext.getArgument("volume", Float.class),
                                                    commandContext.getArgument("pitch", Float.class),
                                                    0.0F
                                                )
                                            )
                                            .then(
                                                CommandManager.argument("minVolume", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                    .executes(
                                                        commandContext -> playSound(
                                                            commandContext.getSource(),
                                                            EntityArgument.getPlayers(commandContext, "targets"),
                                                            IdentifierArgument.getId(commandContext, "sound"),
                                                            soundCategory,
                                                            Vec3dArgument.getVec3d(commandContext, "pos"),
                                                            commandContext.getArgument("volume", Float.class),
                                                            commandContext.getArgument("pitch", Float.class),
                                                            commandContext.getArgument("minVolume", Float.class)
                                                        )
                                                    )
                                            )
                                    )
                            )
                    )
            );
    }

    private static int playSound(
        CommandSourceStack commandSourceStack,
        Collection<ServerPlayerEntity> collection,
        Identifier identifier,
        SoundCategory soundCategory,
        Vec3d vec3d,
        float f,
        float g,
        float h
    ) throws CommandSyntaxException {
        double d = Math.pow(f > 1.0F ? f * 16.0F : 16.0, 2.0);
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            double e = vec3d.x - serverPlayerEntity.x;
            double j = vec3d.y - serverPlayerEntity.y;
            double k = vec3d.z - serverPlayerEntity.z;
            double l = e * e + j * j + k * k;
            Vec3d vec3d2 = vec3d;
            float m = f;
            if (l > d) {
                if (h <= 0.0F) {
                    continue;
                }

                double n = MathHelper.sqrt(l);
                vec3d2 = new Vec3d(serverPlayerEntity.x + e / n * 2.0, serverPlayerEntity.y + j / n * 2.0, serverPlayerEntity.z + k / n * 2.0);
                m = h;
            }

            serverPlayerEntity.networkHandler.sendPacket(new CustomSoundEventS2CPacket(identifier, soundCategory, vec3d2, m, g));
            i++;
        }

        if (i == 0) {
            throw TOO_FAR_AWAY_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.playsound.success.single", identifier, collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.playsound.success.single", identifier, collection.iterator().next().getDisplayName()), true
            );
        }

        return i;
    }
}

