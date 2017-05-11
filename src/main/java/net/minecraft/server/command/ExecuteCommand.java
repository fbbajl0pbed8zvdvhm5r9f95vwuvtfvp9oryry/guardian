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
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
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
    public void run(final MinecraftServer minecraftServer, final CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 5) {
            throw new IncorrectUsageException("commands.execute.usage");
        }

        final Entity entity = parseEntity(minecraftServer, commandSource, strings[0], Entity.class);
        Vec3d vec3d = commandSource.getCommandSourcePos();
        final double d = parseCoordinate(vec3d.x, strings[1], false);
        final double e = parseCoordinate(vec3d.y, strings[2], false);
        final double f = parseCoordinate(vec3d.z, strings[3], false);
        final BlockPos blockPos = new BlockPos(d, e, f);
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
        CommandSource commandSource2 = new CommandSource() {
            @Override
            public String getName() {
                return entity.getName();
            }

            @Override
            public Text getDisplayName() {
                return entity.getDisplayName();
            }

            @Override
            public void sendMessage(Text text) {
                commandSource.sendMessage(text);
            }

            @Override
            public boolean canUseCommand(int i, String stringx) {
                return commandSource.canUseCommand(i, stringx);
            }

            @Override
            public BlockPos getCommandSourceBlockPos() {
                return blockPos;
            }

            @Override
            public Vec3d getCommandSourcePos() {
                return new Vec3d(d, e, f);
            }

            @Override
            public World getCommandSourceWorld() {
                return entity.world;
            }

            @Override
            public Entity asEntity() {
                return entity;
            }

            @Override
            public boolean sendCommandSuccessToOps() {
                return minecraftServer == null || minecraftServer.worlds[0].getGameRules().getBoolean("commandBlockOutput");
            }

            @Override
            public void addResult(CommandResults.Type type, int ix) {
                entity.addResult(type, ix);
            }

            @Override
            public MinecraftServer getServer() {
                return entity.getServer();
            }
        };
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

