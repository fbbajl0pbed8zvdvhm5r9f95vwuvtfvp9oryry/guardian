package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SetBlockCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.setblock.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 4) {
            throw new IncorrectUsageException("commands.setblock.usage");
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = parseBlockPos(commandSource, strings, 0, false);
        Block block = AbstractCommand.parseBlock(commandSource, strings[3]);
        BlockState blockState;
        if (strings.length >= 5) {
            blockState = parseBlockState(block, strings[4]);
        } else {
            blockState = block.defaultState();
        }

        World world = commandSource.getCommandSourceWorld();
        if (!world.isChunkLoaded(blockPos)) {
            throw new CommandException("commands.setblock.outOfWorld");
        }

        NbtCompound nbtCompound = new NbtCompound();
        boolean bl = false;
        if (strings.length >= 7 && block.hasBlockEntity()) {
            String string = parseText(commandSource, strings, 6).getString();

            try {
                nbtCompound = SnbtParser.parse(string);
                bl = true;
            } catch (NbtException nbtException) {
                throw new CommandException("commands.setblock.tagError", nbtException.getMessage());
            }
        }

        if (strings.length >= 6) {
            if ("destroy".equals(strings[5])) {
                world.breakBlock(blockPos, true);
                if (block == Blocks.AIR) {
                    sendSuccess(commandSource, this, "commands.setblock.success");
                    return;
                }
            } else if ("keep".equals(strings[5]) && !world.isAir(blockPos)) {
                throw new CommandException("commands.setblock.noChange");
            }
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity != null) {
            if (blockEntity instanceof Inventory) {
                ((Inventory)blockEntity).clear();
            }

            world.setBlockState(blockPos, Blocks.AIR.defaultState(), block == Blocks.AIR ? 2 : 4);
        }

        if (!world.setBlockState(blockPos, blockState, 2)) {
            throw new CommandException("commands.setblock.noChange");
        }

        if (bl) {
            BlockEntity blockEntity2 = world.getBlockEntity(blockPos);
            if (blockEntity2 != null) {
                nbtCompound.putInt("x", blockPos.getX());
                nbtCompound.putInt("y", blockPos.getY());
                nbtCompound.putInt("z", blockPos.getZ());
                blockEntity2.readNbt(nbtCompound);
            }
        }

        world.onBlockChanged(blockPos, blockState.getBlock(), false);
        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 1);
        sendSuccess(commandSource, this, "commands.setblock.success");
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length > 0 && strings.length <= 3) {
            return suggestCoordinate(strings, 0, blockPos);
        } else if (strings.length == 4) {
            return suggestMatching(strings, Block.REGISTRY.keySet());
        } else {
            return strings.length == 6 ? suggestMatching(strings, "replace", "destroy", "keep") : Collections.emptyList();
        }
    }
}

