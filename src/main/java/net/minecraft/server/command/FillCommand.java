package net.minecraft.server.command;

import com.google.common.collect.Lists;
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

public class FillCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "fill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.fill.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 7) {
            throw new IncorrectUsageException("commands.fill.usage");
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = parseBlockPos(commandSource, strings, 0, false);
        BlockPos blockPos2 = parseBlockPos(commandSource, strings, 3, false);
        Block block = AbstractCommand.parseBlock(commandSource, strings[6]);
        BlockState blockState;
        if (strings.length >= 8) {
            blockState = parseBlockState(block, strings[7]);
        } else {
            blockState = block.defaultState();
        }

        BlockPos blockPos3 = new BlockPos(
            Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ())
        );
        BlockPos blockPos4 = new BlockPos(
            Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ())
        );
        int i = (blockPos4.getX() - blockPos3.getX() + 1) * (blockPos4.getY() - blockPos3.getY() + 1) * (blockPos4.getZ() - blockPos3.getZ() + 1);
        if (i > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", i, 32768);
        }

        if (blockPos3.getY() >= 0 && blockPos4.getY() < 256) {
            World world = commandSource.getCommandSourceWorld();

            for (int j = blockPos3.getZ(); j <= blockPos4.getZ(); j += 16) {
                for (int k = blockPos3.getX(); k <= blockPos4.getX(); k += 16) {
                    if (!world.isChunkLoaded(new BlockPos(k, blockPos4.getY() - blockPos3.getY(), j))) {
                        throw new CommandException("commands.fill.outOfWorld");
                    }
                }
            }

            NbtCompound nbtCompound = new NbtCompound();
            boolean bl = false;
            if (strings.length >= 10 && block.hasBlockEntity()) {
                String string = parseString(strings, 9);

                try {
                    nbtCompound = SnbtParser.parse(string);
                    bl = true;
                } catch (NbtException nbtException) {
                    throw new CommandException("commands.fill.tagError", nbtException.getMessage());
                }
            }

            List<BlockPos> list = Lists.newArrayList();
            i = 0;

            for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos3, blockPos4)) {
                if (strings.length >= 9) {
                    if ("outline".equals(strings[8]) || "hollow".equals(strings[8])) {
                        int l = mutable.getX();
                        int m = mutable.getY();
                        int n = mutable.getZ();
                        if (l != blockPos3.getX()
                            && l != blockPos4.getX()
                            && m != blockPos3.getY()
                            && m != blockPos4.getY()
                            && n != blockPos3.getZ()
                            && n != blockPos4.getZ()) {
                            if ("hollow".equals(strings[8])) {
                                world.setBlockState(mutable, Blocks.AIR.defaultState(), 2);
                                list.add(mutable);
                            }
                            continue;
                        }
                    } else if ("destroy".equals(strings[8])) {
                        world.breakBlock(mutable, true);
                    } else if ("keep".equals(strings[8])) {
                        if (!world.isAir(mutable)) {
                            continue;
                        }
                    } else if ("replace".equals(strings[8]) && !block.hasBlockEntity() && strings.length > 9) {
                        Block block2 = AbstractCommand.parseBlock(commandSource, strings[9]);
                        if (world.getBlockState(mutable).getBlock() != block2
                            || strings.length > 10
                                && !"-1".equals(strings[10])
                                && !"*".equals(strings[10])
                                && !AbstractCommand.parseBlockStatePredicate(block2, strings[10]).apply(world.getBlockState(mutable))) {
                            continue;
                        }
                    }
                }

                BlockEntity blockEntity = world.getBlockEntity(mutable);
                if (blockEntity != null) {
                    if (blockEntity instanceof Inventory) {
                        ((Inventory)blockEntity).clear();
                    }

                    world.setBlockState(mutable, Blocks.BARRIER.defaultState(), block == Blocks.BARRIER ? 2 : 4);
                }

                if (world.setBlockState(mutable, blockState, 2)) {
                    list.add(mutable);
                    i++;
                    if (bl) {
                        BlockEntity blockEntity2 = world.getBlockEntity(mutable);
                        if (blockEntity2 != null) {
                            nbtCompound.putInt("x", mutable.getX());
                            nbtCompound.putInt("y", mutable.getY());
                            nbtCompound.putInt("z", mutable.getZ());
                            blockEntity2.readNbt(nbtCompound);
                        }
                    }
                }
            }

            for (BlockPos blockPos5 : list) {
                Block block3 = world.getBlockState(blockPos5).getBlock();
                world.onBlockChanged(blockPos5, block3, false);
            }

            if (i <= 0) {
                throw new CommandException("commands.fill.failed");
            }

            commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, i);
            sendSuccess(commandSource, this, "commands.fill.success", i);
        } else {
            throw new CommandException("commands.fill.outOfWorld");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length > 0 && strings.length <= 3) {
            return suggestCoordinate(strings, 0, blockPos);
        } else if (strings.length > 3 && strings.length <= 6) {
            return suggestCoordinate(strings, 3, blockPos);
        } else if (strings.length == 7) {
            return suggestMatching(strings, Block.REGISTRY.keySet());
        } else if (strings.length == 9) {
            return suggestMatching(strings, "replace", "destroy", "keep", "hollow", "outline");
        } else {
            return strings.length == 10 && "replace".equals(strings[8]) ? suggestMatching(strings, Block.REGISTRY.keySet()) : Collections.emptyList();
        }
    }
}

