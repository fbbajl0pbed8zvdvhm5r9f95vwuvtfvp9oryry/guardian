package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StatsCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "stats";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.stats.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.stats.usage");
        }

        boolean var3;
        if (var2[0].equals("entity")) {
            var3 = false;
        } else {
            if (!var2[0].equals("block")) {
                throw new IncorrectUsageException("commands.stats.usage");
            }

            var3 = true;
        }

        int var4;
        if (var3) {
            if (var2.length < 5) {
                throw new IncorrectUsageException("commands.stats.block.usage");
            }

            var4 = 4;
        } else {
            if (var2.length < 3) {
                throw new IncorrectUsageException("commands.stats.entity.usage");
            }

            var4 = 2;
        }

        String var5 = var2[var4++];
        if ("set".equals(var5)) {
            if (var2.length < var4 + 3) {
                if (var4 == 5) {
                    throw new IncorrectUsageException("commands.stats.block.set.usage");
                }

                throw new IncorrectUsageException("commands.stats.entity.set.usage");
            }
        } else {
            if (!"clear".equals(var5)) {
                throw new IncorrectUsageException("commands.stats.usage");
            }

            if (var2.length < var4 + 1) {
                if (var4 == 5) {
                    throw new IncorrectUsageException("commands.stats.block.clear.usage");
                }

                throw new IncorrectUsageException("commands.stats.entity.clear.usage");
            }
        }

        CommandResults__Type var6 = CommandResults__Type.byName(var2[var4++]);
        if (var6 == null) {
            throw new CommandException("commands.stats.failed");
        }

        World var7 = var1.getCommandSourceWorld();
        CommandResults var8;
        if (var3) {
            BlockPos var9 = parseBlockPos(var1, var2, 1, false);
            BlockEntity var10 = var7.getBlockEntity(var9);
            if (var10 == null) {
                throw new CommandException("commands.stats.noCompatibleBlock", var9.getX(), var9.getY(), var9.getZ());
            }

            if (var10 instanceof CommandBlockBlockEntity) {
                var8 = ((CommandBlockBlockEntity)var10).getCommandResults();
            } else {
                if (!(var10 instanceof SignBlockEntity)) {
                    throw new CommandException("commands.stats.noCompatibleBlock", var9.getX(), var9.getY(), var9.getZ());
                }

                var8 = ((SignBlockEntity)var10).getCommandResults();
            }
        } else {
            Entity var14 = parseEntity(var1, var2[1]);
            var8 = var14.getCommandResults();
        }

        if ("set".equals(var5)) {
            String var15 = var2[var4++];
            String var17 = var2[var4];
            if (var15.length() == 0 || var17.length() == 0) {
                throw new CommandException("commands.stats.failed");
            }

            CommandResults.updateSourceAndObjective(var8, var6, var15, var17);
            sendSuccess(var1, this, "commands.stats.success", var6.getName(), var17, var15);
        } else if ("clear".equals(var5)) {
            CommandResults.updateSourceAndObjective(var8, var6, null, null);
            sendSuccess(var1, this, "commands.stats.cleared", var6.getName());
        }

        if (var3) {
            BlockPos var16 = parseBlockPos(var1, var2, 1, false);
            BlockEntity var18 = var7.getBlockEntity(var16);
            var18.markDirty();
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, "entity", "block");
        }

        if (var2.length == 2 && var2[0].equals("entity")) {
            return suggestMatching(var2, this.getPlayerNames());
        }

        if (var2.length >= 2 && var2.length <= 4 && var2[0].equals("block")) {
            return suggestCoordinate(var2, 1, var3);
        }

        if ((var2.length != 3 || !var2[0].equals("entity")) && (var2.length != 5 || !var2[0].equals("block"))) {
            if ((var2.length != 4 || !var2[0].equals("entity")) && (var2.length != 6 || !var2[0].equals("block"))) {
                return (var2.length != 6 || !var2[0].equals("entity")) && (var2.length != 8 || !var2[0].equals("block"))
                    ? null
                    : suggestMatching(var2, this.getObjectives());
            } else {
                return suggestMatching(var2, CommandResults__Type.getNames());
            }
        } else {
            return suggestMatching(var2, "set", "clear");
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    protected List getObjectives() {
        Collection var1 = MinecraftServer.getInstance().getWorld(0).getScoreboard().getObjectives();
        ArrayList var2 = Lists.newArrayList();

        for (ScoreboardObjective var4 : var1) {
            if (!var4.getCriterion().isReadOnly()) {
                var2.add(var4.getName());
            }
        }

        return var2;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var1.length > 0 && var1[0].equals("entity") && var2 == 1;
    }
}

