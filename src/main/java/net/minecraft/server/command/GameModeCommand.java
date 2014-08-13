package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;

public class GameModeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "gamemode";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.gamemode.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.gamemode.usage");
        }

        WorldSettings__GameMode var3 = this.parseGameMode(var1, var2[0]);
        ServerPlayerEntity var4 = var2.length >= 2 ? parsePlayer(var1, var2[1]) : asPlayer(var1);
        var4.setGameMode(var3);
        var4.fallDistance = 0.0F;
        if (var1.getCommandSourceWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            var4.sendMessage(new TranslatableText("gameMode.changed"));
        }

        TranslatableText var5 = new TranslatableText("gameMode." + var3.getKey());
        if (var4 != var1) {
            sendSuccess(var1, this, 1, "commands.gamemode.success.other", var4.getName(), var5);
        } else {
            sendSuccess(var1, this, 1, "commands.gamemode.success.self", var5);
        }
    }

    protected WorldSettings__GameMode parseGameMode(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase(WorldSettings__GameMode.SURVIVAL.getKey()) || var2.equalsIgnoreCase("s")) {
            return WorldSettings__GameMode.SURVIVAL;
        } else if (var2.equalsIgnoreCase(WorldSettings__GameMode.CREATIVE.getKey()) || var2.equalsIgnoreCase("c")) {
            return WorldSettings__GameMode.CREATIVE;
        } else if (var2.equalsIgnoreCase(WorldSettings__GameMode.ADVENTURE.getKey()) || var2.equalsIgnoreCase("a")) {
            return WorldSettings__GameMode.ADVENTURE;
        } else {
            return !var2.equalsIgnoreCase(WorldSettings__GameMode.SPECTATOR.getKey()) && !var2.equalsIgnoreCase("sp")
                ? WorldSettings.getGameModeById(parseInt(var2, 0, WorldSettings__GameMode.values().length - 2))
                : WorldSettings__GameMode.SPECTATOR;
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, "survival", "creative", "adventure", "spectator");
        } else {
            return var2.length == 2 ? suggestMatching(var2, this.getPlayerNames()) : null;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 1;
    }
}

