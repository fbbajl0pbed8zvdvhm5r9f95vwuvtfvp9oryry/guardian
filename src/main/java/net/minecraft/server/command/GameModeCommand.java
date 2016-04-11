package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldSettings;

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
    public String getUsage(CommandSource commandSource) {
        return "commands.gamemode.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length <= 0) {
            throw new IncorrectUsageException("commands.gamemode.usage");
        }

        WorldSettings.GameMode gameMode = this.parseGameMode(commandSource, strings[0]);
        PlayerEntity playerEntity = strings.length >= 2 ? parsePlayer(minecraftServer, commandSource, strings[1]) : asPlayer(commandSource);
        playerEntity.setGameMode(gameMode);
        Text text = new TranslatableText("gameMode." + gameMode.getKey());
        if (commandSource.getCommandSourceWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            playerEntity.sendMessage(new TranslatableText("gameMode.changed", text));
        }

        if (playerEntity != commandSource) {
            sendSuccess(commandSource, this, 1, "commands.gamemode.success.other", playerEntity.getName(), text);
        } else {
            sendSuccess(commandSource, this, 1, "commands.gamemode.success.self", text);
        }
    }

    protected WorldSettings.GameMode parseGameMode(CommandSource commandSource, String string) throws InvalidNumberException {
        WorldSettings.GameMode gameMode = WorldSettings.GameMode.byKeyOrDefault(string, WorldSettings.GameMode.NOT_SET);
        return gameMode == WorldSettings.GameMode.NOT_SET
            ? WorldSettings.getGameModeById(parseInt(string, 0, WorldSettings.GameMode.values().length - 2))
            : gameMode;
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "survival", "creative", "adventure", "spectator");
        } else {
            return strings.length == 2 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 1;
    }
}

