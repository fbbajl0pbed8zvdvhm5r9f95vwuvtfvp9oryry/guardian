package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.TranslatableText;

public class StopSoundCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> requiredArgumentBuilder = CommandManager.argument("targets", EntityArgument.players())
            .executes(commandContext -> stopSound(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), null, null))
            .then(
                CommandManager.literal("*")
                    .then(
                        CommandManager.argument("sound", IdentifierArgument.identifier())
                            .suggests(SuggestionProviders.AVAILABLE_SOUNDS)
                            .executes(
                                commandContext -> stopSound(
                                    commandContext.getSource(),
                                    EntityArgument.getPlayers(commandContext, "targets"),
                                    null,
                                    IdentifierArgument.getId(commandContext, "sound")
                                )
                            )
                    )
            );

        for (SoundCategory soundCategory : SoundCategory.values()) {
            requiredArgumentBuilder.then(
                CommandManager.literal(soundCategory.getName())
                    .executes(
                        commandContext -> stopSound(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), soundCategory, null)
                    )
                    .then(
                        CommandManager.argument("sound", IdentifierArgument.identifier())
                            .suggests(SuggestionProviders.AVAILABLE_SOUNDS)
                            .executes(
                                commandContext -> stopSound(
                                    commandContext.getSource(),
                                    EntityArgument.getPlayers(commandContext, "targets"),
                                    soundCategory,
                                    IdentifierArgument.getId(commandContext, "sound")
                                )
                            )
                    )
            );
        }

        commandDispatcher.register(
            CommandManager.literal("stopsound").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).then(requiredArgumentBuilder)
        );
    }

    private static int stopSound(
        CommandSourceStack commandSourceStack,
        Collection<ServerPlayerEntity> collection,
        @Nullable SoundCategory soundCategory,
        @Nullable Identifier identifier
    ) {
        StopSoundS2CPacket stopSoundS2CPacket = new StopSoundS2CPacket(identifier, soundCategory);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendPacket(stopSoundS2CPacket);
        }

        if (soundCategory != null) {
            if (identifier != null) {
                commandSourceStack.sendSuccess(new TranslatableText("commands.stopsound.success.source.sound", identifier, soundCategory.getName()), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableText("commands.stopsound.success.source.any", soundCategory.getName()), true);
            }
        } else if (identifier != null) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.stopsound.success.sourceless.sound", identifier), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.stopsound.success.sourceless.any"), true);
        }

        return collection.size();
    }
}

