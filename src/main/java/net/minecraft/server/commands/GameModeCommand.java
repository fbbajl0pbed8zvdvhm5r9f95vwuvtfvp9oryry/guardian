package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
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
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = (LiteralArgumentBuilder)Commands.literal("gamemode").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        });
        GameType[] var2 = GameType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            GameType gameType = var2[var4];
            if (gameType != GameType.NOT_SET) {
                literalArgumentBuilder.then(((LiteralArgumentBuilder)Commands.literal(gameType.getName()).executes((commandContext) -> {
                    return setMode(commandContext, Collections.singleton(((CommandSourceStack)commandContext.getSource()).getPlayerOrException()), gameType);
                })).then(Commands.argument("target", EntityArgument.players()).executes((commandContext) -> {
                    return setMode(commandContext, EntityArgument.getPlayers(commandContext, "target"), gameType);
                })));
            }
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static void logGamemodeChange(CommandSourceStack commandSourceStack, ServerPlayer serverPlayer, GameType gameType) {
        Component component = new TranslatableComponent("gameMode." + gameType.getName());
        if (commandSourceStack.getEntity() == serverPlayer) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.gamemode.success.self", new Object[]{component}), true);
        } else {
            if (commandSourceStack.getLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK)) {
                serverPlayer.sendMessage(new TranslatableComponent("gameMode.changed", new Object[]{component}), Util.NIL_UUID);
            }

            commandSourceStack.sendSuccess(new TranslatableComponent("commands.gamemode.success.other", new Object[]{serverPlayer.getDisplayName(), component}), true);
        }

    }

    private static int setMode(CommandContext<CommandSourceStack> commandContext, Collection<ServerPlayer> collection, GameType gameType) {
        int i = 0;
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var4.next();
            if (serverPlayer.gameMode.getGameModeForPlayer() != gameType) {
                serverPlayer.setGameMode(gameType);
                logGamemodeChange((CommandSourceStack)commandContext.getSource(), serverPlayer, gameType);
                ++i;
            }
        }

        return i;
    }
}

