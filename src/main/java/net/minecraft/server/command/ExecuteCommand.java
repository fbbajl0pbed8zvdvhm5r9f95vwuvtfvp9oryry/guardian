package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ExecuteCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "execute";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.execute.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 5) {
            throw new IncorrectUsageException("commands.execute.usage");
        }

        Entity entity = parseEntity(minecraftServer, commandSource, strings[0], Entity.class);
        double d = parseCoordinate(entity.x, strings[1], false);
        double e = parseCoordinate(entity.y, strings[2], false);
        double f = parseCoordinate(entity.z, strings[3], false);
        new BlockPos(d, e, f);
        int i = 4;
        if ("detect".equals(strings[4]) && strings.length > 10) {
            World world = entity.getCommandSourceWorld();
            double g = parseCoordinate(d, strings[5], false);
            double h = parseCoordinate(e, strings[6], false);
            double j = parseCoordinate(f, strings[7], false);
            Block block = parseBlock(commandSource, strings[8]);
            BlockPos blockPos2 = new BlockPos(g, h, j);
            if (!world.isChunkLoaded(blockPos2)) {
                throw new CommandException("commands.execute.failed", "detect", entity.getName());
            }

            BlockState blockState = world.getBlockState(blockPos2);
            if (blockState.getBlock() != block) {
                throw new CommandException("commands.execute.failed", "detect", entity.getName());
            }

            if (!AbstractCommand.parseBlockStatePredicate(block, strings[9]).apply(blockState)) {
                throw new CommandException("commands.execute.failed", "detect", entity.getName());
            }

            i = 10;
        }

        String string = parseString(strings, i);
        CommandSource commandSource2 = CommandSourceStack.of(commandSource)
            .withEntity(entity, new Vec3d(d, e, f))
            .withFeedback(minecraftServer.worlds[0].getGameRules().getBoolean("commandBlockOutput"));
        CommandHandler commandHandler = minecraftServer.getCommandHandler();

        try {
            int k = commandHandler.run(commandSource2, string);
            if (k < 1) {
                throw new CommandException("commands.execute.allInvocationsFailed", string);
            }
        } catch (Throwable throwable) {
            throw new CommandException("commands.execute.failed", string, entity.getName());
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else if (strings.length > 1 && strings.length <= 4) {
            return suggestCoordinate(strings, 1, blockPos);
        } else if (strings.length > 5 && strings.length <= 8 && "detect".equals(strings[4])) {
            return suggestCoordinate(strings, 5, blockPos);
        } else {
            return strings.length == 9 && "detect".equals(strings[4]) ? suggestMatching(strings, Block.REGISTRY.keySet()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

