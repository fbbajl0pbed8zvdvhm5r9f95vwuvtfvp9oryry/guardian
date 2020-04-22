package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class DefaultGameModeCommands {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = (LiteralArgumentBuilder)Commands.literal("defaultgamemode").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        });
        GameType[] var2 = GameType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            GameType gameType = var2[var4];
            if (gameType != GameType.NOT_SET) {
                literalArgumentBuilder.then(Commands.literal(gameType.getName()).executes((commandContext) -> {
                    return setMode((CommandSourceStack)commandContext.getSource(), gameType);
                }));
            }
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int setMode(CommandSourceStack commandSourceStack, GameType gameType) {
        int i = 0;
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        minecraftServer.setDefaultGameType(gameType);
        if (minecraftServer.getForceGameType()) {
            Iterator var4 = minecraftServer.getPlayerList().getPlayers().iterator();

            while(var4.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var4.next();
                if (serverPlayer.gameMode.getGameModeForPlayer() != gameType) {
                    serverPlayer.setGameMode(gameType);
                    ++i;
                }
            }
        }

        commandSourceStack.sendSuccess(new TranslatableComponent("commands.defaultgamemode.success", new Object[]{gameType.getDisplayName()}), true);
        return i;
    }
}

