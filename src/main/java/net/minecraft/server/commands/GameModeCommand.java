package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;

public class GameModeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("gamemode")
            .requires(commandSourceStack -> commandSourceStack.hasPermission(2));

        for (GameType gameType : GameType.values()) {
            if (gameType != GameType.NOT_SET) {
                literalArgumentBuilder.then(
                    Commands.literal(gameType.getName())
                        .executes(commandContext -> setMode(commandContext, Collections.singleton(commandContext.getSource().getPlayerOrException()), gameType))
                        .then(
                            Commands.argument("target", EntityArgument.players())
                                .executes(commandContext -> setMode(commandContext, EntityArgument.getPlayers(commandContext, "target"), gameType))
                        )
                );
            }
        }

        dispatcher.register(literalArgumentBuilder);
    }

    private static void logGamemodeChange(CommandSourceStack source, ServerPlayer player, GameType gameType) {
        Component component = new TranslatableComponent("gameMode." + gameType.getName());
        if (source.getEntity() == player) {
            source.sendSuccess(new TranslatableComponent("commands.gamemode.success.self", component), true);
        } else {
            if (source.getLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK)) {
                player.sendMessage(new TranslatableComponent("gameMode.changed", component), Util.NIL_UUID);
            }

            source.sendSuccess(new TranslatableComponent("commands.gamemode.success.other", player.getDisplayName(), component), true);
        }
    }

    private static int setMode(CommandContext<CommandSourceStack> source, Collection<ServerPlayer> players, GameType gameType) {
        int i = 0;

        for (ServerPlayer serverPlayer : players) {
            if (serverPlayer.gameMode.getGameModeForPlayer() != gameType) {
                serverPlayer.setGameMode(gameType);
                logGamemodeChange(source.getSource(), serverPlayer, gameType);
                i++;
            }
        }

        return i;
    }
}

