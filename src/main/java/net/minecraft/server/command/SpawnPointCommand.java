package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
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
    public String getUsage(CommandSource var1) {
        return "commands.spawnpoint.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2.length < 4) {
            throw new IncorrectUsageException("commands.spawnpoint.usage");
        }

        ServerPlayerEntity var3 = var2.length > 0 ? parsePlayer(var1, var2[0]) : asPlayer(var1);
        BlockPos var4 = var2.length > 3 ? parseBlockPos(var1, var2, 1, true) : var3.getCommandSourceBlockPos();
        if (var3.world != null) {
            var3.setSpawnPoint(var4, true);
            sendSuccess(var1, this, "commands.spawnpoint.success", var3.getName(), var4.getX(), var4.getY(), var4.getZ());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
        } else {
            return var2.length > 1 && var2.length <= 4 ? suggestCoordinate(var2, 1, var3) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

