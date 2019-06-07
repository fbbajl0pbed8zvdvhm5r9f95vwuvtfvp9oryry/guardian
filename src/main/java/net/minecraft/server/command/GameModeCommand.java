package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

public class GameModeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("gamemode")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (GameMode gameMode : GameMode.values()) {
            if (gameMode != GameMode.NOT_SET) {
                literalArgumentBuilder.then(
                    CommandManager.literal(gameMode.getKey())
                        .executes(commandContext -> set(commandContext, Collections.singleton(commandContext.getSource().getPlayerOrThrow()), gameMode))
                        .then(
                            CommandManager.argument("target", EntityArgument.players())
                                .executes(commandContext -> set(commandContext, EntityArgument.getPlayers(commandContext, "target"), gameMode))
                        )
                );
            }
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static void notifyChanged(CommandSourceStack commandSourceStack, ServerPlayerEntity serverPlayerEntity, GameMode gameMode) {
        Text text = new TranslatableText("gameMode." + gameMode.getKey());
        if (commandSourceStack.getEntity() == serverPlayerEntity) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.gamemode.success.self", text), true);
        } else {
            if (commandSourceStack.getWorld().getGameRules().getBoolean(GameRules.SEND_COMMAND_FEEDBACK)) {
                serverPlayerEntity.sendMessage(new TranslatableText("gameMode.changed", text));
            }

            commandSourceStack.sendSuccess(new TranslatableText("commands.gamemode.success.other", serverPlayerEntity.getDisplayName(), text), true);
        }
    }

    private static int set(CommandContext<CommandSourceStack> commandContext, Collection<ServerPlayerEntity> collection, GameMode gameMode) {
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            if (serverPlayerEntity.interactionManager.getGameMode() != gameMode) {
                serverPlayerEntity.setGameMode(gameMode);
                notifyChanged(commandContext.getSource(), serverPlayerEntity, gameMode);
                i++;
            }
        }

        return i;
    }
}

