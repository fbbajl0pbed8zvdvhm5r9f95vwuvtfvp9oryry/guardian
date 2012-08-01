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
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.tp.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        MinecraftServer var3 = MinecraftServer.getInstance();
        ServerPlayerEntity var4;
        if (var2.length != 2 && var2.length != 4) {
            var4 = (ServerPlayerEntity)asPlayer(var1);
        } else {
            var4 = var3.getPlayerManager().get(var2[0]);
            if (var4 == null) {
                throw new PlayerNotFoundException();
            }
        }

        if (var2.length != 3 && var2.length != 4) {
            if (var2.length == 1 || var2.length == 2) {
                ServerPlayerEntity var13 = var3.getPlayerManager().get(var2[var2.length - 1]);
                if (var13 == null) {
                    throw new PlayerNotFoundException();
                }

                var4.networkHandler.teleport(var13.x, var13.y, var13.z, var13.yaw, var13.pitch);
                sendSuccess(var1, "commands.tp.success", var4.getName(), var13.getName());
            }
        } else if (var4.world != null) {
            int var5 = var2.length - 3;
            int var6 = 30000000;
            int var7 = parseInt(var1, var2[var5++], -var6, var6);
            int var8 = parseInt(var1, var2[var5++], 0, 256);
            int var9 = parseInt(var1, var2[var5++], -var6, var6);
            var4.teleport(var7 + 0.5F, var8, var9 + 0.5F);
            sendSuccess(var1, "commands.tp.coordinates", var4.getName(), var7, var8, var9);
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }
}

