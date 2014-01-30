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
        ServerPlayerEntity var3 = var2.length == 0 ? asPlayer(var1) : parsePlayer(var1, var2[0]);
        if (var2.length == 4) {
            if (var3.world != null) {
                BlockPos var4 = parseBlockPos(var1, var2, 1, true);
                var3.setSpawnPoint(var4, true);
                sendSuccess(var1, this, "commands.spawnpoint.success", var3.getName(), var4.getX(), var4.getY(), var4.getZ());
            }
        } else {
            if (var2.length > 1) {
                throw new IncorrectUsageException("commands.spawnpoint.usage");
            }

            BlockPos var5 = var3.getCommandSourceBlockPos();
            var3.setSpawnPoint(var5, true);
            sendSuccess(var1, this, "commands.spawnpoint.success", var3.getName(), var5.getX(), var5.getY(), var5.getZ());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

