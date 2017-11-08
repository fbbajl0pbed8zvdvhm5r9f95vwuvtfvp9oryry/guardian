package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class KickCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("kick")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .executes(
                            commandContext -> kick(
                                commandContext.getSource(),
                                EntityArgument.getPlayers(commandContext, "targets"),
                                new TranslatableText("multiplayer.disconnect.kicked")
                            )
                        )
                        .then(
                            CommandManager.argument("reason", MessageArgument.message())
                                .executes(
                                    commandContext -> kick(
                                        commandContext.getSource(),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        MessageArgument.getMessage(commandContext, "reason")
                                    )
                                )
                        )
                )
        );
    }

    private static int kick(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Text text) {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendDisconnect(text);
            commandSourceStack.sendSuccess(new TranslatableText("commands.kick.success", serverPlayerEntity.getDisplayName(), text), true);
        }

        return collection.size();
    }
}

