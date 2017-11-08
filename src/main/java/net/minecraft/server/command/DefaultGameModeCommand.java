package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;

public class DefaultGameModeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("defaultgamemode")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (GameMode gameMode : GameMode.values()) {
            if (gameMode != GameMode.NOT_SET) {
                literalArgumentBuilder.then(
                    CommandManager.literal(gameMode.getKey()).executes(commandContext -> setDefault(commandContext.getSource(), gameMode))
                );
            }
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int setDefault(CommandSourceStack commandSourceStack, GameMode gameMode) {
        int i = 0;
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        minecraftServer.setDefaultGameMode(gameMode);
        if (minecraftServer.shouldForceGameMode()) {
            for (ServerPlayerEntity serverPlayerEntity : minecraftServer.getPlayerManager().getAll()) {
                if (serverPlayerEntity.interactionManager.getGameMode() != gameMode) {
                    serverPlayerEntity.setGameMode(gameMode);
                    i++;
                }
            }
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.defaultgamemode.success", gameMode.getDisplayName()), true);
        return i;
    }
}

