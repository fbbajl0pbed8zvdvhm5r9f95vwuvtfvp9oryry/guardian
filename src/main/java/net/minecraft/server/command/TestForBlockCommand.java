package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TestForBlockCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "testforblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.testforblock.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 4) {
            throw new IncorrectUsageException("commands.testforblock.usage");
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = parseBlockPos(commandSource, strings, 0, false);
        Block block = parseBlock(commandSource, strings[3]);
        if (block == null) {
            throw new InvalidNumberException("commands.setblock.notFound", strings[3]);
        }

        World world = commandSource.getCommandSourceWorld();
        if (!world.isChunkLoaded(blockPos)) {
            throw new CommandException("commands.testforblock.outOfWorld");
        }

        NbtCompound nbtCompound = new NbtCompound();
        boolean bl = false;
        if (strings.length >= 6 && block.hasBlockEntity()) {
            String string = parseText(commandSource, strings, 5).getString();

            try {
                nbtCompound = SnbtParser.parse(string);
                bl = true;
            } catch (NbtException nbtException) {
                throw new CommandException("commands.setblock.tagError", nbtException.getMessage());
            }
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block2 = blockState.getBlock();
        if (block2 != block) {
            throw new CommandException(
                "commands.testforblock.failed.tile", blockPos.getX(), blockPos.getY(), blockPos.getZ(), block2.getName(), block.getName()
            );
        }

        if (strings.length >= 5 && !AbstractCommand.parseBlockStatePredicate(block, strings[4]).apply(blockState)) {
            try {
                int i = blockState.getBlock().getMetadataFromState(blockState);
                throw new CommandException(
                    "commands.testforblock.failed.data", blockPos.getX(), blockPos.getY(), blockPos.getZ(), i, Integer.parseInt(strings[4])
                );
            } catch (NumberFormatException numberFormatException) {
                throw new CommandException(
                    "commands.testforblock.failed.data", blockPos.getX(), blockPos.getY(), blockPos.getZ(), strings[4], blockState.toString()
                );
            }
        } else {
            if (bl) {
                BlockEntity blockEntity = world.getBlockEntity(blockPos);
                if (blockEntity == null) {
                    throw new CommandException("commands.testforblock.failed.tileEntity", blockPos.getX(), blockPos.getY(), blockPos.getZ());
                }

                NbtCompound nbtCompound2 = blockEntity.writeNbt(new NbtCompound());
                if (!NbtUtils.matches(nbtCompound, nbtCompound2, true)) {
                    throw new CommandException("commands.testforblock.failed.nbt", blockPos.getX(), blockPos.getY(), blockPos.getZ());
                }
            }

            commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 1);
            sendSuccess(commandSource, this, "commands.testforblock.success", blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length > 0 && strings.length <= 3) {
            return suggestCoordinate(strings, 0, blockPos);
        } else {
            return strings.length == 4 ? suggestMatching(strings, Block.REGISTRY.keySet()) : Collections.emptyList();
        }
    }
}

