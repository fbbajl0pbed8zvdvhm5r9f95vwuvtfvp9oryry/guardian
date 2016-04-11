package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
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

public class BlockDataCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "blockdata";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.blockdata.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 4) {
            throw new IncorrectUsageException("commands.blockdata.usage");
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = parseBlockPos(commandSource, strings, 0, false);
        World world = commandSource.getCommandSourceWorld();
        if (!world.isChunkLoaded(blockPos)) {
            throw new CommandException("commands.blockdata.outOfWorld");
        }

        BlockState blockState = world.getBlockState(blockPos);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity == null) {
            throw new CommandException("commands.blockdata.notValid");
        }

        NbtCompound nbtCompound = new NbtCompound();
        blockEntity.writeNbt(nbtCompound);
        NbtCompound nbtCompound2 = (NbtCompound)nbtCompound.copy();

        NbtCompound nbtCompound3;
        try {
            nbtCompound3 = SnbtParser.parse(parseText(commandSource, strings, 3).getString());
        } catch (NbtException nbtException) {
            throw new CommandException("commands.blockdata.tagError", nbtException.getMessage());
        }

        nbtCompound.merge(nbtCompound3);
        nbtCompound.putInt("x", blockPos.getX());
        nbtCompound.putInt("y", blockPos.getY());
        nbtCompound.putInt("z", blockPos.getZ());
        if (nbtCompound.equals(nbtCompound2)) {
            throw new CommandException("commands.blockdata.failed", nbtCompound.toString());
        }

        blockEntity.readNbt(nbtCompound);
        blockEntity.markDirty();
        world.notifyBlockChanged(blockPos, blockState, blockState, 3);
        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 1);
        sendSuccess(commandSource, this, "commands.blockdata.success", nbtCompound.toString());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length > 0 && strings.length <= 3 ? suggestCoordinate(strings, 0, blockPos) : Collections.emptyList();
    }
}

