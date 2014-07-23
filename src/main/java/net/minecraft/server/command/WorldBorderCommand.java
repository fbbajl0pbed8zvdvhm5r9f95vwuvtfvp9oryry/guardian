package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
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
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.worldborder.usage");
        }

        WorldBorder var3 = this.getWorldBorder();
        if (var2[0].equals("set")) {
            if (var2.length != 2 && var2.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.set.usage");
            }

            double var4 = var3.getSizeLerpTarget();
            double var6 = parseDouble(var2[1], 1.0, 6.0E7);
            int var8 = var2.length > 2 ? parseInt(var2[2], 0) * 1000 : 0;
            if (var8 > 0) {
                var3.setSize(var4, var6, var8);
                if (var4 > var6) {
                    sendSuccess(
                        var1,
                        this,
                        "commands.worldborder.setSlowly.shrink.success",
                        String.format("%.1f", var6),
                        String.format("%.1f", var4),
                        MathHelper.floor(var8 / 1000)
                    );
                } else {
                    sendSuccess(
                        var1,
                        this,
                        "commands.worldborder.setSlowly.grow.success",
                        String.format("%.1f", var6),
                        String.format("%.1f", var4),
                        MathHelper.floor(var8 / 1000)
                    );
                }
            } else {
                var3.setSize(var6);
                sendSuccess(var1, this, "commands.worldborder.set.success", String.format("%.1f", var6), String.format("%.1f", var4));
            }
        } else if (var2[0].equals("add")) {
            if (var2.length != 2 && var2.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.add.usage");
            }

            double var9 = var3.getLerpSize();
            double var17 = var9 + parseDouble(var2[1], -var9, 6.0E7 - var9);
            int var20 = var3.getLerpTime() + (var2.length > 2 ? parseInt(var2[2], 0) * 1000 : 0);
            if (var20 > 0) {
                var3.setSize(var9, var17, var20);
                if (var9 > var17) {
                    sendSuccess(
                        var1,
                        this,
                        "commands.worldborder.setSlowly.shrink.success",
                        String.format("%.1f", var17),
                        String.format("%.1f", var9),
                        MathHelper.floor(var20 / 1000)
                    );
                } else {
                    sendSuccess(
                        var1,
                        this,
                        "commands.worldborder.setSlowly.grow.success",
                        String.format("%.1f", var17),
                        String.format("%.1f", var9),
                        MathHelper.floor(var20 / 1000)
                    );
                }
            } else {
                var3.setSize(var17);
                sendSuccess(var1, this, "commands.worldborder.set.success", String.format("%.1f", var17), String.format("%.1f", var9));
            }
        } else if (var2[0].equals("center")) {
            if (var2.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.center.usage");
            }

            BlockPos var10 = var1.getCommandSourceBlockPos();
            double var5 = parseCoordinate(var10.getX() + 0.5, var2[1], true);
            double var7 = parseCoordinate(var10.getZ() + 0.5, var2[2], true);
            var3.setCenter(var5, var7);
            sendSuccess(var1, this, "commands.worldborder.center.success", var5, var7);
        } else if (var2[0].equals("damage")) {
            if (var2.length < 2) {
                throw new IncorrectUsageException("commands.worldborder.damage.usage");
            }

            if (var2[1].equals("buffer")) {
                if (var2.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.damage.buffer.usage");
                }

                double var11 = parseDouble(var2[2], 0.0);
                double var18 = var3.getSafeZone();
                var3.setSafeZone(var11);
                sendSuccess(var1, this, "commands.worldborder.damage.buffer.success", String.format("%.1f", var11), String.format("%.1f", var18));
            } else if (var2[1].equals("amount")) {
                if (var2.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.damage.amount.usage");
                }

                double var12 = parseDouble(var2[2], 0.0);
                double var19 = var3.getDamagePerBlock();
                var3.setDamagePerBlock(var12);
                sendSuccess(var1, this, "commands.worldborder.damage.amount.success", String.format("%.2f", var12), String.format("%.2f", var19));
            }
        } else if (var2[0].equals("warning")) {
            if (var2.length < 2) {
                throw new IncorrectUsageException("commands.worldborder.warning.usage");
            }

            int var13 = parseInt(var2[2], 0);
            if (var2[1].equals("time")) {
                if (var2.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.warning.time.usage");
                }

                int var15 = var3.getWarningTime();
                var3.setWarningTime(var13);
                sendSuccess(var1, this, "commands.worldborder.warning.time.success", var13, var15);
            } else if (var2[1].equals("distance")) {
                if (var2.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.warning.distance.usage");
                }

                int var16 = var3.getWarningDistance();
                var3.setWarningDistance(var13);
                sendSuccess(var1, this, "commands.worldborder.warning.distance.success", var13, var16);
            }
        } else if (var2[0].equals("get")) {
            double var14 = var3.getLerpSize();
            var1.addResult(CommandResults__Type.QUERY_RESULT, MathHelper.floor(var14 + 0.5));
            var1.sendMessage(new TranslatableText("commands.worldborder.get.success", String.format("%.0f", var14)));
        }
    }

    protected WorldBorder getWorldBorder() {
        return MinecraftServer.getInstance().worlds[0].getWorldBorder();
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "set", "center", "damage", "warning", "add", "get");
        } else if (var2.length == 2 && var2[0].equals("damage")) {
            return suggestMatching(var2, "buffer", "amount");
        } else {
            return var2.length == 2 && var2[0].equals("warning") ? suggestMatching(var2, "time", "distance") : null;
        }
    }
}

