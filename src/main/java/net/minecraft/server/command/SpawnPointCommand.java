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
        return var1.translate("commands.spawnpoint.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? getAsPlayer(var1) : getPlayer(var1, var2[0]);
        if (var2.length == 4) {
            if (var3.world != null) {
                int var4 = 1;
                int var5 = 30000000;
                int var6 = getClampedInt(var1, var2[var4++], -var5, var5);
                int var7 = getClampedInt(var1, var2[var4++], 0, 256);
                int var8 = getClampedInt(var1, var2[var4++], -var5, var5);
                var3.method_4573(new BlockPos(var6, var7, var8), true);
                method_2890(var1, "commands.spawnpoint.success", var3.getTranslationKey(), var6, var7, var8);
            }
        } else {
            if (var2.length > 1) {
                throw new IncorrectUsageException("commands.spawnpoint.usage");
            }

            BlockPos var12 = var3.getPosition();
            var3.method_4573(var12, true);
            method_2890(var1, "commands.spawnpoint.success", var3.getTranslationKey(), var12.x, var12.y, var12.z);
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

