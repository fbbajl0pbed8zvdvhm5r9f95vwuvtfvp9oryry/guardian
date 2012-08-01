package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;

public class GameModeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "gamemode";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.gamemode.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            WorldSettings__GameMode var3 = this.parseGameMode(var1, var2[0]);
            PlayerEntity var4 = var2.length >= 2 ? this.getPlayer(var2[1]) : asPlayer(var1);
            var4.setGameMode(var3);
            String var5 = I18n.translate("gameMode." + var3.getKey());
            if (var4 != var1) {
                sendSuccess(var1, 1, "commands.gamemode.success.other", var4.getName(), var5);
            } else {
                sendSuccess(var1, 1, "commands.gamemode.success.self", var5);
            }
        } else {
            throw new IncorrectUsageException("commands.gamemode.usage");
        }
    }

    protected WorldSettings__GameMode parseGameMode(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase(WorldSettings__GameMode.SURVIVAL.getKey()) || var2.equalsIgnoreCase("s")) {
            return WorldSettings__GameMode.SURVIVAL;
        } else if (var2.equalsIgnoreCase(WorldSettings__GameMode.CREATIVE.getKey()) || var2.equalsIgnoreCase("c")) {
            return WorldSettings__GameMode.CREATIVE;
        } else {
            return !var2.equalsIgnoreCase(WorldSettings__GameMode.ADVENTURE.getKey()) && !var2.equalsIgnoreCase("a")
                ? WorldSettings.getGameModeById(parseInt(var1, var2, 0, WorldSettings__GameMode.values().length - 2))
                : WorldSettings__GameMode.ADVENTURE;
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "survival", "creative", "adventure");
        } else {
            return var2.length == 2 ? suggestMatching(var2, this.getPlayerNames()) : null;
        }
    }

    protected PlayerEntity getPlayer(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getInstance().getPlayerManager().get(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }
}

