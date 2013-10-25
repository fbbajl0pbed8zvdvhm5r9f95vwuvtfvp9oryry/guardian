package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class TeleportCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "tp";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.tp.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        ServerPlayerEntity var3;
        if (var2.length != 2 && var2.length != 4) {
            var3 = getAsPlayer(var1);
        } else {
            var3 = getPlayer(var1, var2[0]);
            if (var3 == null) {
                throw new PlayerNotFoundException();
            }
        }

        if (var2.length != 3 && var2.length != 4) {
            if (var2.length == 1 || var2.length == 2) {
                ServerPlayerEntity var14 = getPlayer(var1, var2[var2.length - 1]);
                if (var14 == null) {
                    throw new PlayerNotFoundException();
                }

                if (var14.world != var3.world) {
                    method_2890(var1, "commands.tp.notSameDimension");
                    return;
                }

                var3.startRiding(null);
                var3.networkHandler.requestTeleport(var14.x, var14.y, var14.z, var14.yaw, var14.pitch);
                method_2890(var1, "commands.tp.success", var3.getTranslationKey(), var14.getTranslationKey());
            }
        } else if (var3.world != null) {
            int var4 = var2.length - 3;
            double var5 = method_6332(var1, var3.x, var2[var4++]);
            double var7 = method_6333(var1, var3.y, var2[var4++], 0, 0);
            double var9 = method_6332(var1, var3.z, var2[var4++]);
            var3.startRiding(null);
            var3.method_2577(var5, var7, var9);
            method_2890(var1, "commands.tp.success.coordinates", var3.getTranslationKey(), var5, var7, var9);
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

