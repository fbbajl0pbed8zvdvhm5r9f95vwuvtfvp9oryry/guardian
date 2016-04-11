package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.stats.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.stats.usage");
        }

        boolean bl;
        if (strings[0].equals("entity")) {
            bl = false;
        } else {
            if (!strings[0].equals("block")) {
                throw new IncorrectUsageException("commands.stats.usage");
            }

            bl = true;
        }

        int i;
        if (bl) {
            if (strings.length < 5) {
                throw new IncorrectUsageException("commands.stats.block.usage");
            }

            i = 4;
        } else {
            if (strings.length < 3) {
                throw new IncorrectUsageException("commands.stats.entity.usage");
            }

            i = 2;
        }

        String string = strings[i++];
        if ("set".equals(string)) {
            if (strings.length < i + 3) {
                if (i == 5) {
                    throw new IncorrectUsageException("commands.stats.block.set.usage");
                }

                throw new IncorrectUsageException("commands.stats.entity.set.usage");
            }
        } else {
            if (!"clear".equals(string)) {
                throw new IncorrectUsageException("commands.stats.usage");
            }

            if (strings.length < i + 1) {
                if (i == 5) {
                    throw new IncorrectUsageException("commands.stats.block.clear.usage");
                }

                throw new IncorrectUsageException("commands.stats.entity.clear.usage");
            }
        }

        CommandResults.Type type = CommandResults.Type.byName(strings[i++]);
        if (type == null) {
            throw new CommandException("commands.stats.failed");
        }

        World world = commandSource.getCommandSourceWorld();
        CommandResults commandResults;
        if (bl) {
            BlockPos blockPos = parseBlockPos(commandSource, strings, 1, false);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity == null) {
                throw new CommandException("commands.stats.noCompatibleBlock", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            if (blockEntity instanceof CommandBlockBlockEntity) {
                commandResults = ((CommandBlockBlockEntity)blockEntity).getCommandResults();
            } else {
                if (!(blockEntity instanceof SignBlockEntity)) {
                    throw new CommandException("commands.stats.noCompatibleBlock", blockPos.getX(), blockPos.getY(), blockPos.getZ());
                }

                commandResults = ((SignBlockEntity)blockEntity).getCommandResults();
            }
        } else {
            Entity entity = parseEntity(minecraftServer, commandSource, strings[1]);
            commandResults = entity.getCommandResults();
        }

        if ("set".equals(string)) {
            String string2 = strings[i++];
            String string3 = strings[i];
            if (string2.isEmpty() || string3.isEmpty()) {
                throw new CommandException("commands.stats.failed");
            }

            CommandResults.updateSourceAndObjective(commandResults, type, string2, string3);
            sendSuccess(commandSource, this, "commands.stats.success", type.getName(), string3, string2);
        } else if ("clear".equals(string)) {
            CommandResults.updateSourceAndObjective(commandResults, type, null, null);
            sendSuccess(commandSource, this, "commands.stats.cleared", type.getName());
        }

        if (bl) {
            BlockPos blockPos2 = parseBlockPos(commandSource, strings, 1, false);
            BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
            blockEntity2.markDirty();
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "entity", "block");
        }

        if (strings.length == 2 && strings[0].equals("entity")) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        }

        if (strings.length >= 2 && strings.length <= 4 && strings[0].equals("block")) {
            return suggestCoordinate(strings, 1, blockPos);
        }

        if ((strings.length != 3 || !strings[0].equals("entity")) && (strings.length != 5 || !strings[0].equals("block"))) {
            if ((strings.length != 4 || !strings[0].equals("entity")) && (strings.length != 6 || !strings[0].equals("block"))) {
                return (strings.length != 6 || !strings[0].equals("entity")) && (strings.length != 8 || !strings[0].equals("block"))
                    ? Collections.emptyList()
                    : suggestMatching(strings, this.getObjectives(minecraftServer));
            } else {
                return suggestMatching(strings, CommandResults.Type.getNames());
            }
        } else {
            return suggestMatching(strings, "set", "clear");
        }
    }

    protected List<String> getObjectives(MinecraftServer minecraftServer) {
        Collection<ScoreboardObjective> collection = minecraftServer.getWorld(0).getScoreboard().getObjectives();
        List<String> list = Lists.newArrayList();

        for (ScoreboardObjective scoreboardObjective : collection) {
            if (!scoreboardObjective.getCriterion().isReadOnly()) {
                list.add(scoreboardObjective.getName());
            }
        }

        return list;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return strings.length > 0 && strings[0].equals("entity") && i == 1;
    }
}

