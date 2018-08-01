package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class TellCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register(
            CommandManager.literal("msg")
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .then(
                            CommandManager.argument("message", MessageArgument.message())
                                .executes(
                                    commandContext -> tell(
                                        commandContext.getSource(),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        MessageArgument.getMessage(commandContext, "message")
                                    )
                                )
                        )
                )
        );
        commandDispatcher.register(CommandManager.literal("tell").redirect(literalCommandNode));
        commandDispatcher.register(CommandManager.literal("w").redirect(literalCommandNode));
    }

    private static int tell(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Text text) {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.sendMessage(
                new TranslatableText("commands.message.display.incoming", commandSourceStack.getDisplayName(), text.deepCopy())
                    .setFormatting(Formatting.GRAY, Formatting.ITALIC)
            );
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.message.display.outgoing", serverPlayerEntity.getDisplayName(), text.deepCopy())
                    .setFormatting(Formatting.GRAY, Formatting.ITALIC),
                false
            );
        }

        return collection.size();
    }
}

