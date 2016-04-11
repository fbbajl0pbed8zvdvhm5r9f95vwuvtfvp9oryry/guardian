package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBox;

public class TestForBlocksCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "testforblocks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.compare.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 9) {
            throw new IncorrectUsageException("commands.compare.usage");
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = parseBlockPos(commandSource, strings, 0, false);
        BlockPos blockPos2 = parseBlockPos(commandSource, strings, 3, false);
        BlockPos blockPos3 = parseBlockPos(commandSource, strings, 6, false);
        StructureBox structureBox = new StructureBox(blockPos, blockPos2);
        StructureBox structureBox2 = new StructureBox(blockPos3, blockPos3.add(structureBox.getDiagonal()));
        int i = structureBox.getSpanX() * structureBox.getSpanY() * structureBox.getSpanZ();
        if (i > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", i, 524288);
        }

        if (structureBox.minY >= 0 && structureBox.maxY < 256 && structureBox2.minY >= 0 && structureBox2.maxY < 256) {
            World world = commandSource.getCommandSourceWorld();
            if (world.isAreaLoaded(structureBox) && world.isAreaLoaded(structureBox2)) {
                boolean bl = false;
                if (strings.length > 9 && strings[9].equals("masked")) {
                    bl = true;
                }

                i = 0;
                BlockPos blockPos4 = new BlockPos(
                    structureBox2.minX - structureBox.minX, structureBox2.minY - structureBox.minY, structureBox2.minZ - structureBox.minZ
                );
                BlockPos.Mutable mutable = new BlockPos.Mutable();
                BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                for (int j = structureBox.minZ; j <= structureBox.maxZ; j++) {
                    for (int k = structureBox.minY; k <= structureBox.maxY; k++) {
                        for (int l = structureBox.minX; l <= structureBox.maxX; l++) {
                            mutable.set(l, k, j);
                            mutable2.set(l + blockPos4.getX(), k + blockPos4.getY(), j + blockPos4.getZ());
                            boolean bl2 = false;
                            BlockState blockState = world.getBlockState(mutable);
                            if (!bl || blockState.getBlock() != Blocks.AIR) {
                                if (blockState == world.getBlockState(mutable2)) {
                                    BlockEntity blockEntity = world.getBlockEntity(mutable);
                                    BlockEntity blockEntity2 = world.getBlockEntity(mutable2);
                                    if (blockEntity != null && blockEntity2 != null) {
                                        NbtCompound nbtCompound = new NbtCompound();
                                        blockEntity.writeNbt(nbtCompound);
                                        nbtCompound.remove("x");
                                        nbtCompound.remove("y");
                                        nbtCompound.remove("z");
                                        NbtCompound nbtCompound2 = new NbtCompound();
                                        blockEntity2.writeNbt(nbtCompound2);
                                        nbtCompound2.remove("x");
                                        nbtCompound2.remove("y");
                                        nbtCompound2.remove("z");
                                        if (!nbtCompound.equals(nbtCompound2)) {
                                            bl2 = true;
                                        }
                                    } else if (blockEntity != null) {
                                        bl2 = true;
                                    }
                                } else {
                                    bl2 = true;
                                }

                                i++;
                                if (bl2) {
                                    throw new CommandException("commands.compare.failed");
                                }
                            }
                        }
                    }
                }

                commandSource.addResult(CommandResults.Type.AFFECTED_BLOCKS, i);
                sendSuccess(commandSource, this, "commands.compare.success", i);
            } else {
                throw new CommandException("commands.compare.outOfWorld");
            }
        } else {
            throw new CommandException("commands.compare.outOfWorld");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length > 0 && strings.length <= 3) {
            return suggestCoordinate(strings, 0, blockPos);
        } else if (strings.length > 3 && strings.length <= 6) {
            return suggestCoordinate(strings, 3, blockPos);
        } else if (strings.length > 6 && strings.length <= 9) {
            return suggestCoordinate(strings, 6, blockPos);
        } else {
            return strings.length == 10 ? suggestMatching(strings, "masked", "all") : Collections.emptyList();
        }
    }
}

