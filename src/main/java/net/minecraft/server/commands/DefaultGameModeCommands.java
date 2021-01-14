package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class DefaultGameModeCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("defaultgamemode")
            .requires(commandSourceStack -> commandSourceStack.hasPermission(2));

        for (GameType gameType : GameType.values()) {
            if (gameType != GameType.NOT_SET) {
                literalArgumentBuilder.then(Commands.literal(gameType.getName()).executes(commandContext -> setMode(commandContext.getSource(), gameType)));
            }
        }

        dispatcher.register(literalArgumentBuilder);
    }

    /**
     * Set Gametype of player who ran the command
     */
    private static int setMode(CommandSourceStack commandSource, GameType gamemode) {
        int i = 0;
        MinecraftServer minecraftServer = commandSource.getServer();
        minecraftServer.setDefaultGameType(gamemode);
        if (minecraftServer.getForceGameType()) {
            for (ServerPlayer serverPlayer : minecraftServer.getPlayerList().getPlayers()) {
                if (serverPlayer.gameMode.getGameModeForPlayer() != gamemode) {
                    serverPlayer.setGameMode(gamemode);
                    i++;
                }
            }
        }

        commandSource.sendSuccess(new TranslatableComponent("commands.defaultgamemode.success", gamemode.getDisplayName()), true);
        return i;
    }
}

