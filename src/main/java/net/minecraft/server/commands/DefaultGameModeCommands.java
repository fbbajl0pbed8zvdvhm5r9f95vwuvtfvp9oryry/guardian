package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class DefaultGameModeCommands {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("defaultgamemode").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("gamemode", GameModeArgument.gameMode()).executes((commandContext) -> {
            return setMode((CommandSourceStack)commandContext.getSource(), GameModeArgument.getGameMode(commandContext, "gamemode"));
        })));
    }

    private static int setMode(CommandSourceStack commandSourceStack, GameType gameType) {
        int i = 0;
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        minecraftServer.setDefaultGameType(gameType);
        GameType gameType2 = minecraftServer.getForcedGameType();
        if (gameType2 != null) {
            Iterator var5 = minecraftServer.getPlayerList().getPlayers().iterator();

            while(var5.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var5.next();
                if (serverPlayer.setGameMode(gameType2)) {
                    ++i;
                }
            }
        }

        commandSourceStack.sendSuccess(() -> {
            return Component.translatable("commands.defaultgamemode.success", gameType.getLongDisplayName());
        }, true);
        return i;
    }
}

