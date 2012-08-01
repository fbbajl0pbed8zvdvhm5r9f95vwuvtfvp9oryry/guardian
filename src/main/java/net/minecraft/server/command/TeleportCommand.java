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
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.tp.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        MinecraftServer var3 = MinecraftServer.getServer();
        ServerPlayerEntity var4;
        if (var2.length != 2 && var2.length != 4) {
            var4 = (ServerPlayerEntity)method_2895(var1);
        } else {
            var4 = var3.getPlayerManager().getPlayer(var2[0]);
            if (var4 == null) {
                throw new PlayerNotFoundException();
            }
        }

        if (var2.length != 3 && var2.length != 4) {
            if (var2.length == 1 || var2.length == 2) {
                ServerPlayerEntity var13 = var3.getPlayerManager().getPlayer(var2[var2.length - 1]);
                if (var13 == null) {
                    throw new PlayerNotFoundException();
                }

                var4.field_2823.requestTeleport(var13.x, var13.y, var13.z, var13.yaw, var13.pitch);
                method_2890(var1, "commands.tp.success", var4.getTranslationKey(), var13.getTranslationKey());
            }
        } else if (var4.world != null) {
            int var5 = var2.length - 3;
            int var6 = 30000000;
            int var7 = getClampedInt(var1, var2[var5++], -var6, var6);
            int var8 = getClampedInt(var1, var2[var5++], 0, 256);
            int var9 = getClampedInt(var1, var2[var5++], -var6, var6);
            var4.setPosition(var7 + 0.5F, var8, var9 + 0.5F);
            method_2890(var1, "commands.tp.coordinates", var4.getTranslationKey(), var7, var8, var9);
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }
}

