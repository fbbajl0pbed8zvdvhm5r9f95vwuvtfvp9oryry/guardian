package net.minecraft.server.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.WorldSettings;

public class DefaultGameModeCommand extends GameModeCommand {
    @Override
    public String getName() {
        return "defaultgamemode";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.defaultgamemode.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length <= 0) {
            throw new IncorrectUsageException("commands.defaultgamemode.usage");
        }

        WorldSettings.GameMode gameMode = this.parseGameMode(commandSource, strings[0]);
        this.setDefault(gameMode);
        sendSuccess(commandSource, this, "commands.defaultgamemode.success", new TranslatableText("gameMode." + gameMode.getKey()));
    }

    protected void setDefault(WorldSettings.GameMode gameMode) {
        MinecraftServer minecraftServer = MinecraftServer.getInstance();
        minecraftServer.setDefaultGameMode(gameMode);
        if (minecraftServer.shouldForceGameMode()) {
            for (ServerPlayerEntity serverPlayerEntity : MinecraftServer.getInstance().getPlayerManager().getAll()) {
                serverPlayerEntity.setGameMode(gameMode);
                serverPlayerEntity.fallDistance = 0.0F;
            }
        }
    }
}

