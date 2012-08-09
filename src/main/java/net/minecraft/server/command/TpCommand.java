package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class TpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "tp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.tp.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        ServerPlayerEntity var3;
        if (var2.length != 2 && var2.length != 4) {
            var3 = asPlayer(var1);
        } else {
            var3 = parsePlayer(var1, var2[0]);
            if (var3 == null) {
                throw new PlayerNotFoundException();
            }
        }

        if (var2.length != 3 && var2.length != 4) {
            if (var2.length == 1 || var2.length == 2) {
                ServerPlayerEntity var12 = parsePlayer(var1, var2[var2.length - 1]);
                if (var12 == null) {
                    throw new PlayerNotFoundException();
                }

                var3.networkHandler.teleport(var12.x, var12.y, var12.z, var12.yaw, var12.pitch);
                sendSuccess(var1, "commands.tp.success", var3.getName(), var12.getName());
            }
        } else if (var3.world != null) {
            int var4 = var2.length - 3;
            int var5 = 30000000;
            int var6 = parseInt(var1, var2[var4++], -var5, var5);
            int var7 = parseInt(var1, var2[var4++], 0, 256);
            int var8 = parseInt(var1, var2[var4++], -var5, var5);
            var3.teleport(var6 + 0.5F, var7, var8 + 0.5F);
            sendSuccess(var1, "commands.tp.coordinates", var3.getName(), var6, var7, var8);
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

