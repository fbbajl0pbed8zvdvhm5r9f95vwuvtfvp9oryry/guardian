package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.worldborder.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.worldborder.usage");
        }

        WorldBorder worldBorder = this.getWorldBorder(minecraftServer);
        if ("set".equals(strings[0])) {
            if (strings.length != 2 && strings.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.set.usage");
            }

            double d = worldBorder.getSizeLerpTarget();
            double e = parseDouble(strings[1], 1.0, 6.0E7);
            long l = strings.length > 2 ? parseLong(strings[2], 0L, 9223372036854775L) * 1000L : 0L;
            if (l > 0L) {
                worldBorder.setSize(d, e, l);
                if (d > e) {
                    sendSuccess(
                        commandSource,
                        this,
                        "commands.worldborder.setSlowly.shrink.success",
                        String.format("%.1f", e),
                        String.format("%.1f", d),
                        Long.toString(l / 1000L)
                    );
                } else {
                    sendSuccess(
                        commandSource,
                        this,
                        "commands.worldborder.setSlowly.grow.success",
                        String.format("%.1f", e),
                        String.format("%.1f", d),
                        Long.toString(l / 1000L)
                    );
                }
            } else {
                worldBorder.setSize(e);
                sendSuccess(commandSource, this, "commands.worldborder.set.success", String.format("%.1f", e), String.format("%.1f", d));
            }
        } else if ("add".equals(strings[0])) {
            if (strings.length != 2 && strings.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.add.usage");
            }

            double f = worldBorder.getLerpSize();
            double g = f + parseDouble(strings[1], -f, 6.0E7 - f);
            long m = worldBorder.getLerpTime() + (strings.length > 2 ? parseLong(strings[2], 0L, 9223372036854775L) * 1000L : 0L);
            if (m > 0L) {
                worldBorder.setSize(f, g, m);
                if (f > g) {
                    sendSuccess(
                        commandSource,
                        this,
                        "commands.worldborder.setSlowly.shrink.success",
                        String.format("%.1f", g),
                        String.format("%.1f", f),
                        Long.toString(m / 1000L)
                    );
                } else {
                    sendSuccess(
                        commandSource,
                        this,
                        "commands.worldborder.setSlowly.grow.success",
                        String.format("%.1f", g),
                        String.format("%.1f", f),
                        Long.toString(m / 1000L)
                    );
                }
            } else {
                worldBorder.setSize(g);
                sendSuccess(commandSource, this, "commands.worldborder.set.success", String.format("%.1f", g), String.format("%.1f", f));
            }
        } else if ("center".equals(strings[0])) {
            if (strings.length != 3) {
                throw new IncorrectUsageException("commands.worldborder.center.usage");
            }

            BlockPos blockPos = commandSource.getCommandSourceBlockPos();
            double h = parseCoordinate(blockPos.getX() + 0.5, strings[1], true);
            double i = parseCoordinate(blockPos.getZ() + 0.5, strings[2], true);
            worldBorder.setCenter(h, i);
            sendSuccess(commandSource, this, "commands.worldborder.center.success", h, i);
        } else if ("damage".equals(strings[0])) {
            if (strings.length < 2) {
                throw new IncorrectUsageException("commands.worldborder.damage.usage");
            }

            if ("buffer".equals(strings[1])) {
                if (strings.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.damage.buffer.usage");
                }

                double j = parseDouble(strings[2], 0.0);
                double k = worldBorder.getSafeZone();
                worldBorder.setSafeZone(j);
                sendSuccess(commandSource, this, "commands.worldborder.damage.buffer.success", String.format("%.1f", j), String.format("%.1f", k));
            } else if ("amount".equals(strings[1])) {
                if (strings.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.damage.amount.usage");
                }

                double n = parseDouble(strings[2], 0.0);
                double o = worldBorder.getDamagePerBlock();
                worldBorder.setDamagePerBlock(n);
                sendSuccess(commandSource, this, "commands.worldborder.damage.amount.success", String.format("%.2f", n), String.format("%.2f", o));
            }
        } else if ("warning".equals(strings[0])) {
            if (strings.length < 2) {
                throw new IncorrectUsageException("commands.worldborder.warning.usage");
            }

            if ("time".equals(strings[1])) {
                if (strings.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.warning.time.usage");
                }

                int p = parseInt(strings[2], 0);
                int q = worldBorder.getWarningTime();
                worldBorder.setWarningTime(p);
                sendSuccess(commandSource, this, "commands.worldborder.warning.time.success", p, q);
            } else if ("distance".equals(strings[1])) {
                if (strings.length != 3) {
                    throw new IncorrectUsageException("commands.worldborder.warning.distance.usage");
                }

                int r = parseInt(strings[2], 0);
                int s = worldBorder.getWarningDistance();
                worldBorder.setWarningDistance(r);
                sendSuccess(commandSource, this, "commands.worldborder.warning.distance.success", r, s);
            }
        } else {
            if (!"get".equals(strings[0])) {
                throw new IncorrectUsageException("commands.worldborder.usage");
            }

            double t = worldBorder.getLerpSize();
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, MathHelper.floor(t + 0.5));
            commandSource.sendMessage(new TranslatableText("commands.worldborder.get.success", String.format("%.0f", t)));
        }
    }

    protected WorldBorder getWorldBorder(MinecraftServer minecraftServer) {
        return minecraftServer.worlds[0].getWorldBorder();
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "set", "center", "damage", "warning", "add", "get");
        } else if (strings.length == 2 && "damage".equals(strings[0])) {
            return suggestMatching(strings, "buffer", "amount");
        } else if (strings.length >= 2 && strings.length <= 3 && "center".equals(strings[0])) {
            return suggestHorizontalCoordinate(strings, 1, blockPos);
        } else {
            return strings.length == 2 && "warning".equals(strings[0]) ? suggestMatching(strings, "time", "distance") : Collections.emptyList();
        }
    }
}

