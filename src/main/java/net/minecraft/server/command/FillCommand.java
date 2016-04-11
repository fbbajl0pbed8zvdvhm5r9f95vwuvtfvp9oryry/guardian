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
        int i = 0;
        if (strings.length >= 8) {
            i = parseInt(strings[7], 0, 15);
        }

        BlockPos blockPos3 = new BlockPos(
            Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ())
        );
        BlockPos blockPos4 = new BlockPos(
            Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ())
        );
        int j = (blockPos4.getX() - blockPos3.getX() + 1) * (blockPos4.getY() - blockPos3.getY() + 1) * (blockPos4.getZ() - blockPos3.getZ() + 1);
        if (j > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", j, 32768);
        }

        if (blockPos3.getY() >= 0 && blockPos4.getY() < 256) {
            World world = commandSource.getCommandSourceWorld();

            for (int k = blockPos3.getZ(); k <= blockPos4.getZ(); k += 16) {
                for (int l = blockPos3.getX(); l <= blockPos4.getX(); l += 16) {
                    if (!world.isChunkLoaded(new BlockPos(l, blockPos4.getY() - blockPos3.getY(), k))) {
                        throw new CommandException("commands.fill.outOfWorld");
                    }
                }
            }

            NbtCompound nbtCompound = new NbtCompound();
            boolean bl = false;
            if (strings.length >= 10 && block.hasBlockEntity()) {
                String string = parseText(commandSource, strings, 9).getString();

                try {
                    nbtCompound = SnbtParser.parse(string);
                    bl = true;
                } catch (NbtException nbtException) {
                    throw new CommandException("commands.fill.tagError", nbtException.getMessage());
                }
            }

            List<BlockPos> list = Lists.newArrayList();
            j = 0;

            for (int m = blockPos3.getZ(); m <= blockPos4.getZ(); m++) {
                for (int n = blockPos3.getY(); n <= blockPos4.getY(); n++) {
                    for (int o = blockPos3.getX(); o <= blockPos4.getX(); o++) {
                        BlockPos blockPos5 = new BlockPos(o, n, m);
                        if (strings.length >= 9) {
                            if (!strings[8].equals("outline") && !strings[8].equals("hollow")) {
                                if (strings[8].equals("destroy")) {
                                    world.breakBlock(blockPos5, true);
                                } else if (strings[8].equals("keep")) {
                                    if (!world.isAir(blockPos5)) {
                                        continue;
                                    }
                                } else if (strings[8].equals("replace") && !block.hasBlockEntity()) {
                                    if (strings.length > 9) {
                                        Block block2 = AbstractCommand.parseBlock(commandSource, strings[9]);
                                        if (world.getBlockState(blockPos5).getBlock() != block2) {
                                            continue;
                                        }
                                    }

                                    if (strings.length > 10) {
                                        int p = AbstractCommand.parseInt(strings[10]);
                                        BlockState blockState = world.getBlockState(blockPos5);
                                        if (blockState.getBlock().getMetadataFromState(blockState) != p) {
                                            continue;
                                        }
                                    }
                                }
                            } else if (o != blockPos3.getX()
                                && o != blockPos4.getX()
                                && n != blockPos3.getY()
                                && n != blockPos4.getY()
                                && m != blockPos3.getZ()
                                && m != blockPos4.getZ()) {
                                if (strings[8].equals("hollow")) {
                                    world.setBlockState(blockPos5, Blocks.AIR.defaultState(), 2);
                                    list.add(blockPos5);
                                }
                                continue;
                            }
                        }

                        BlockEntity blockEntity = world.getBlockEntity(blockPos5);
                        if (blockEntity != null) {
                            if (blockEntity instanceof Inventory) {
                                ((Inventory)blockEntity).clear();
                            }

                            world.setBlockState(blockPos5, Blocks.BARRIER.defaultState(), block == Blocks.BARRIER ? 2 : 4);
                        }

                        BlockState blockState2 = block.getStateFromMetadata(i);
                        if (world.setBlockState(blockPos5, blockState2, 2)) {
                            list.add(blockPos5);
                            j++;
                            if (bl) {
                                BlockEntity blockEntity2 = world.getBlockEntity(blockPos5);
                                if (blockEntity2 != null) {
                                    nbtCompound.putInt("x", blockPos5.getX());
                                    nbtCompound.putInt("y", blockPos5.getY());
                                    nbtCompound.putInt("z", blockPos5.getZ());
                                    blockEntity2.readNbt(nbtCompound);
                                }
                            }
                        }
                    }
                }
            }

            for (BlockPos blockPos6 : list) {
                Block block3 = world.getBlockState(blockPos6).getBlock();
                world.onBlockChanged(blockPos6, block3);
            }

            if (j <= 0) {
                throw new CommandException("commands.fill.failed");
            }

            commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, j);
            sendSuccess(commandSource, this, "commands.fill.success", j);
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

