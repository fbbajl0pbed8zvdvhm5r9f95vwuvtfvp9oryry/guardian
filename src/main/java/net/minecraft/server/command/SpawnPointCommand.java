package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class SpawnPointCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "spawnpoint";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.spawnpoint.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 1 && var2.length < 4) {
            throw new IncorrectUsageException("commands.spawnpoint.usage");
        }

        ServerPlayerEntity var3 = var2.length > 0 ? getPlayer(var1, var2[0]) : getAsPlayer(var1);
        BlockPos var4 = var2.length > 3 ? getBlockPos(var1, var2, 1, true) : var3.getBlockPos();
        if (var3.world != null) {
            var3.setPlayerSpawn(var4, true);
            run(var1, this, "commands.spawnpoint.success", var3.getTranslationKey(), var4.getX(), var4.getY(), var4.getZ());
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
        } else {
            return var2.length > 1 && var2.length <= 4 ? method_10707(var2, 1, var3) : null;
        }
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

