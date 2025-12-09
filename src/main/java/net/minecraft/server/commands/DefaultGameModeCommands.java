package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameType;

public class DefaultGameModeCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("defaultgamemode")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(
                    Commands.argument("gamemode", GameModeArgument.gameMode())
                        .executes(commandContext -> setMode(commandContext.getSource(), GameModeArgument.getGameMode(commandContext, "gamemode")))
                )
        );
    }

    /**
     * Sets the {@link net.minecraft.world.level.GameType} of the player who ran the command.
     */
    private static int setMode(CommandSourceStack commandSource, GameType gamemode) {
        MinecraftServer minecraftServer = commandSource.getServer();
        minecraftServer.setDefaultGameType(gamemode);
        int i = minecraftServer.enforceGameTypeForPlayers(minecraftServer.getForcedGameType());
        commandSource.sendSuccess(() -> Component.translatable("commands.defaultgamemode.success", gamemode.getLongDisplayName()), true);
        return i;
    }
}

