package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.util.math.Vec3i;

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
        return var1.sendMessage("commands.spawnpoint.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = null;
        if (var2.length >= 1) {
            var3 = parsePlayer(var1, var2[0]);
        } else if (var2.length == 0) {
            var3 = asPlayer(var1);
        }

        if (var3 != null) {
            if (var2.length == 4) {
                if (var3.world != null) {
                    int var4 = 1;
                    int var5 = 30000000;
                    int var6 = parseInt(var1, var2[var4++], -var5, var5);
                    int var7 = parseInt(var1, var2[var4++], 0, 256);
                    int var8 = parseInt(var1, var2[var4++], -var5, var5);
                    var3.setSpawnPoint(new Vec3i(var6, var7, var8));
                    sendSuccess(var1, "commands.spawnpoint.success", var3.getName(), var6, var7, var8);
                }
            } else {
                if (var2.length > 1) {
                    throw new IncorrectUsageException("commands.spawnpoint.usage");
                }

                Vec3i var12 = var3.getCommandSourceBlockPos();
                var3.setSpawnPoint(var12);
                sendSuccess(var1, "commands.spawnpoint.success", var3.getName(), var12.x, var12.y, var12.z);
            }
        } else {
            throw new IncorrectUsageException("commands.spawnpoint.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(int var1) {
        return var1 == 0;
    }
}

