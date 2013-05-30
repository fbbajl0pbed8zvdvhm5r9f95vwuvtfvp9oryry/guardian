package net.minecraft.server.command;

import net.minecraft.locale.I18n;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.WorldSettings__GameMode;

public class DefaultGameModeCommand extends GameModeCommand {
    @Override
    public String getName() {
        return "defaultgamemode";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.defaultgamemode.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            WorldSettings__GameMode var3 = this.parseGameMode(var1, var2[0]);
            this.setDefault(var3);
            String var4 = I18n.translate("gameMode." + var3.getKey());
            sendSuccess(var1, "commands.defaultgamemode.success", var4);
        } else {
            throw new IncorrectUsageException("commands.defaultgamemode.usage");
        }
    }

    protected void setDefault(WorldSettings__GameMode var1) {
        MinecraftServer var2 = MinecraftServer.getInstance();
        var2.setDefaultGameMode(var1);
        if (var2.shouldForceGameMode()) {
            for (ServerPlayerEntity var4 : MinecraftServer.getInstance().getPlayerManager().players) {
                var4.setGameMode(var1);
                var4.fallDistance = 0.0F;
            }
        }
    }
}

