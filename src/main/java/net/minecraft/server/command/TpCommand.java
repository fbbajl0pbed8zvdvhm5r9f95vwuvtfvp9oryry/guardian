package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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
                ServerPlayerEntity var14 = parsePlayer(var1, var2[var2.length - 1]);
                if (var14 == null) {
                    throw new PlayerNotFoundException();
                }

                if (var14.world != var3.world) {
                    sendSuccess(var1, "commands.tp.notSameDimension");
                    return;
                }

                var3.startRiding(null);
                var3.networkHandler.teleport(var14.x, var14.y, var14.z, var14.yaw, var14.pitch);
                sendSuccess(var1, "commands.tp.success", var3.getName(), var14.getName());
            }
        } else if (var3.world != null) {
            int var4 = var2.length - 3;
            double var5 = this.parseCoordinate(var1, var3.x, var2[var4++]);
            double var7 = this.parseCoordinate(var1, var3.y, var2[var4++], 0, 0);
            double var9 = this.parseCoordinate(var1, var3.z, var2[var4++]);
            var3.startRiding(null);
            var3.teleport(var5, var7, var9);
            sendSuccess(var1, "commands.tp.success.coordinates", var3.getName(), var5, var7, var9);
        }
    }

    private double parseCoordinate(CommandSource var1, double var2, String var4) {
        return this.parseCoordinate(var1, var2, var4, -30000000, 30000000);
    }

    private double parseCoordinate(CommandSource var1, double var2, String var4, int var5, int var6) {
        boolean var7 = var4.startsWith("~");
        double var8 = var7 ? var2 : 0.0;
        if (!var7 || var4.length() > 1) {
            boolean var10 = var4.contains(".");
            if (var7) {
                var4 = var4.substring(1);
            }

            var8 += parseDouble(var1, var4);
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
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

