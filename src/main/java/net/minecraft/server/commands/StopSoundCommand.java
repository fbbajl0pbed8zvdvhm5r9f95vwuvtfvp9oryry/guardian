package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Collection;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public class StopSoundCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> requiredArgumentBuilder = (RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).executes((commandContext) -> {
            return stopSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), (SoundSource)null, (ResourceLocation)null);
        })).then(Commands.literal("*").then(Commands.argument("sound", ResourceLocationArgument.id()).suggests(SuggestionProviders.AVAILABLE_SOUNDS).executes((commandContext) -> {
            return stopSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), (SoundSource)null, ResourceLocationArgument.getId(commandContext, "sound"));
        })));
        SoundSource[] var2 = SoundSource.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            SoundSource soundSource = var2[var4];
            requiredArgumentBuilder.then(((LiteralArgumentBuilder)Commands.literal(soundSource.getName()).executes((commandContext) -> {
                return stopSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), soundSource, (ResourceLocation)null);
            })).then(Commands.argument("sound", ResourceLocationArgument.id()).suggests(SuggestionProviders.AVAILABLE_SOUNDS).executes((commandContext) -> {
                return stopSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), soundSource, ResourceLocationArgument.getId(commandContext, "sound"));
            })));
        }

        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("stopsound").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(requiredArgumentBuilder));
    }

    private static int stopSound(CommandSourceStack commandSourceStack, Collection<ServerPlayer> collection, @Nullable SoundSource soundSource, @Nullable ResourceLocation resourceLocation) {
        ClientboundStopSoundPacket clientboundStopSoundPacket = new ClientboundStopSoundPacket(resourceLocation, soundSource);
        Iterator var5 = collection.iterator();

        while(var5.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var5.next();
            serverPlayer.connection.send(clientboundStopSoundPacket);
        }

        if (soundSource != null) {
            if (resourceLocation != null) {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.stopsound.success.source.sound", Component.translationArg(resourceLocation), soundSource.getName());
                }, true);
            } else {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.stopsound.success.source.any", soundSource.getName());
                }, true);
            }
        } else if (resourceLocation != null) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.stopsound.success.sourceless.sound", Component.translationArg(resourceLocation));
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.stopsound.success.sourceless.any");
            }, true);
        }

        return collection.size();
    }
}

