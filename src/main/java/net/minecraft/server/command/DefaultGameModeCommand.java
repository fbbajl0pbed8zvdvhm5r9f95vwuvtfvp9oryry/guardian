package net.minecraft.server.command;

import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;
import net.minecraft.world.GameMode;

public class DefaultGameModeCommand extends GameModeCommand {
    @Override
    public String getCommandName() {
        return "defaultgamemode";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.defaultgamemode.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            GameMode var3 = this.method_3540(var1, var2[0]);
            this.method_3461(var3);
            method_2890(var1, "commands.defaultgamemode.success", ChatMessage.createTranslateMessage("gameMode." + var3.getGameModeName()));
        } else {
            throw new IncorrectUsageException("commands.defaultgamemode.usage");
        }
    }

    protected void method_3461(GameMode var1) {
        MinecraftServer var2 = MinecraftServer.getServer();
        var2.method_2999(var1);
        if (var2.shouldForceGameMode()) {
            for (ServerPlayerEntity var4 : MinecraftServer.getServer().getPlayerManager().players) {
                var4.method_3170(var1);
                var4.fallDistance = 0.0F;
            }
        }
    }
}

