package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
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
        return var1.translate("commands.tp.usage");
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
                var3.field_2823.requestTeleport(var14.x, var14.y, var14.z, var14.yaw, var14.pitch);
                method_2890(var1, "commands.tp.success", var3.getTranslationKey(), var14.getTranslationKey());
            }
        } else if (var3.world != null) {
            int var4 = var2.length - 3;
            double var5 = this.method_4404(var1, var3.x, var2[var4++]);
            double var7 = this.method_4405(var1, var3.y, var2[var4++], 0, 0);
            double var9 = this.method_4404(var1, var3.z, var2[var4++]);
            var3.startRiding(null);
            var3.setPosition(var5, var7, var9);
            method_2890(var1, "commands.tp.success.coordinates", var3.getTranslationKey(), var5, var7, var9);
        }
    }

    private double method_4404(CommandSource var1, double var2, String var4) {
        return this.method_4405(var1, var2, var4, -30000000, 30000000);
    }

    private double method_4405(CommandSource var1, double var2, String var4, int var5, int var6) {
        boolean var7 = var4.startsWith("~");
        double var8 = var7 ? var2 : 0.0;
        if (!var7 || var4.length() > 1) {
            boolean var10 = var4.contains(".");
            if (var7) {
                var4 = var4.substring(1);
            }

            var8 += getDouble(var1, var4);
            if (!var10 && !var7) {
                var8 += 0.5;
            }
        }

        if (var5 != 0 || var6 != 0) {
            if (var8 < var5) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", var8, var5);
            }

            if (var8 > var6) {
                throw new InvalidNumberException("commands.generic.double.tooBig", var8, var6);
            }
        }

        return var8;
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

