package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.border.WorldBorder;

public class WorldBorderCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "worldborder";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.worldborder.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        WorldBorder var3 = this.getWorldBorder();
        if (var2.length >= 1) {
            if (var2[0].equals("set")) {
                if (var2.length != 2 && var2.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.set.usage");
                }

                double var9 = var3.getLerpSize();
                double var6 = parseDouble(var2[1], 1.0, 6.0E7);
                int var8 = var2.length > 2 ? parseInt(var2[2], 0) * 1000 : 0;
                if (var8 > 0) {
                    var3.setSize(var9, var6, var8);
                    if (var9 > var6) {
                        sendSuccess(var1, this, "commands.worldborder.setSlowly.shrink.success", String.format("%.1f", var6), String.format("%.1f", var9), var8);
                    } else {
                        sendSuccess(var1, this, "commands.worldborder.setSlowly.grow.success", String.format("%.1f", var6), String.format("%.1f", var9), var8);
                    }
                } else {
                    var3.setSize(var6);
                    sendSuccess(var1, this, "commands.worldborder.set.success", String.format("%.1f", var6), String.format("%.1f", var9));
                }

                return;
            }

            if (var2[0].equals("center")) {
                if (var2.length == 3) {
                    BlockPos var4 = var1.getCommandSourceBlockPos();
                    double var5 = parseCoordinate(var4.getX() + 0.5, var2[1], true);
                    double var7 = parseCoordinate(var4.getZ() + 0.5, var2[2], true);
                    var3.setCenter(var5, var7);
                    sendSuccess(var1, this, "commands.worldborder.center.success", var5, var7);
                    return;
                }

                throw new IncorrectUsageException("commands.worldborder.center.usage");
            }
        }

        throw new IncorrectUsageException("commands.worldborder.usage");
    }

    protected WorldBorder getWorldBorder() {
        return MinecraftServer.getInstance().worlds[0].getWorldBorder();
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, "set", "center") : null;
    }
}

