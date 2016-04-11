package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class SpawnPointCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "spawnpoint";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.spawnpoint.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length > 1 && strings.length < 4) {
            throw new IncorrectUsageException("commands.spawnpoint.usage");
        }

        ServerPlayerEntity serverPlayerEntity = strings.length > 0 ? parsePlayer(minecraftServer, commandSource, strings[0]) : asPlayer(commandSource);
        BlockPos blockPos = strings.length > 3 ? parseBlockPos(commandSource, strings, 1, true) : serverPlayerEntity.getCommandSourceBlockPos();
        if (serverPlayerEntity.world != null) {
            serverPlayerEntity.setSpawnPoint(blockPos, true);
            sendSuccess(commandSource, this, "commands.spawnpoint.success", serverPlayerEntity.getName(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length > 1 && strings.length <= 4 ? suggestCoordinate(strings, 1, blockPos) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

