package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.BlockPredicateArgument;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class CloneCommand {
    private static final SimpleCommandExceptionType OVERLAP_EXCEPTION = new SimpleCommandExceptionType(
        "commands.clone.overlap", "The source and destination areas cannot overlap"
    );
    private static final ParameterizedCommandExceptionType AREA_TOO_LARGE_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.clone.toobig", "Too many blocks in the specified area (maximum ${max}, specified ${count})", "max", "count"
    );
    private static final SimpleCommandExceptionType CLONE_FAILED_EXCEPTION = new SimpleCommandExceptionType("commands.clone.failed", "No blocks were cloned");
    public static final Predicate<BlockPointer> AIR_FILTER = blockPointer -> blockPointer.getState().getMaterial() != Material.AIR;

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("clone")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("begin", BlockPosArgument.blockPos())
                        .then(
                            CommandManager.argument("end", BlockPosArgument.blockPos())
                                .then(
                                    CommandManager.argument("destination", BlockPosArgument.blockPos())
                                        .executes(
                                            commandContext -> clone(
                                                commandContext.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                blockPointer -> true,
                                                CloneCommand.Mode.NORMAL
                                            )
                                        )
                                        .then(
                                            CommandManager.literal("replace")
                                                .executes(
                                                    commandContext -> clone(
                                                        commandContext.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                        blockPointer -> true,
                                                        CloneCommand.Mode.NORMAL
                                                    )
                                                )
                                                .then(
                                                    CommandManager.literal("force")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                blockPointer -> true,
                                                                CloneCommand.Mode.FORCE
                                                            )
                                                        )
                                                )
                                                .then(
                                                    CommandManager.literal("move")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                blockPointer -> true,
                                                                CloneCommand.Mode.MOVE
                                                            )
                                                        )
                                                )
                                                .then(
                                                    CommandManager.literal("normal")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                blockPointer -> true,
                                                                CloneCommand.Mode.NORMAL
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("masked")
                                                .executes(
                                                    commandContext -> clone(
                                                        commandContext.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                        AIR_FILTER,
                                                        CloneCommand.Mode.NORMAL
                                                    )
                                                )
                                                .then(
                                                    CommandManager.literal("force")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                AIR_FILTER,
                                                                CloneCommand.Mode.FORCE
                                                            )
                                                        )
                                                )
                                                .then(
                                                    CommandManager.literal("move")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                AIR_FILTER,
                                                                CloneCommand.Mode.MOVE
                                                            )
                                                        )
                                                )
                                                .then(
                                                    CommandManager.literal("normal")
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                AIR_FILTER,
                                                                CloneCommand.Mode.NORMAL
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("filtered")
                                                .then(
                                                    CommandManager.argument("filter", BlockPredicateArgument.blockPredicate())
                                                        .executes(
                                                            commandContext -> clone(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                BlockPredicateArgument.getBlockPredicate(commandContext, "filter"),
                                                                CloneCommand.Mode.NORMAL
                                                            )
                                                        )
                                                        .then(
                                                            CommandManager.literal("force")
                                                                .executes(
                                                                    commandContext -> clone(
                                                                        commandContext.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                        BlockPredicateArgument.getBlockPredicate(commandContext, "filter"),
                                                                        CloneCommand.Mode.FORCE
                                                                    )
                                                                )
                                                        )
                                                        .then(
                                                            CommandManager.literal("move")
                                                                .executes(
                                                                    commandContext -> clone(
                                                                        commandContext.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                        BlockPredicateArgument.getBlockPredicate(commandContext, "filter"),
                                                                        CloneCommand.Mode.MOVE
                                                                    )
                                                                )
                                                        )
                                                        .then(
                                                            CommandManager.literal("normal")
                                                                .executes(
                                                                    commandContext -> clone(
                                                                        commandContext.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "begin"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                        BlockPredicateArgument.getBlockPredicate(commandContext, "filter"),
                                                                        CloneCommand.Mode.NORMAL
                                                                    )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int clone(
        CommandSourceStack commandSourceStack,
        BlockPos blockPos,
        BlockPos blockPos2,
        BlockPos blockPos3,
        Predicate<BlockPointer> predicate,
        CloneCommand.Mode mode
    ) throws CommandSyntaxException {
        StructureBox structureBox = new StructureBox(blockPos, blockPos2);
        StructureBox structureBox2 = new StructureBox(blockPos3, blockPos3.add(structureBox.getDiagonal()));
        if (!mode.allowsOverlap() && structureBox2.intersects(structureBox)) {
            throw OVERLAP_EXCEPTION.create();
        }

        int i = structureBox.getSpanX() * structureBox.getSpanY() * structureBox.getSpanZ();
        if (i >= 32768) {
            throw AREA_TOO_LARGE_EXCEPTION.create(32768, i);
        }

        ServerWorld serverWorld = commandSourceStack.getWorld();
        if (serverWorld.isAreaLoaded(structureBox) && serverWorld.isAreaLoaded(structureBox2)) {
            List<CloneCommand.ClonedBlock> list = Lists.newArrayList();
            List<CloneCommand.ClonedBlock> list2 = Lists.newArrayList();
            List<CloneCommand.ClonedBlock> list3 = Lists.newArrayList();
            Deque<BlockPos> deque = Lists.newLinkedList();
            BlockPos blockPos4 = new BlockPos(
                structureBox2.minX - structureBox.minX, structureBox2.minY - structureBox.minY, structureBox2.minZ - structureBox.minZ
            );

            for (int j = structureBox.minZ; j <= structureBox.maxZ; j++) {
                for (int k = structureBox.minY; k <= structureBox.maxY; k++) {
                    for (int l = structureBox.minX; l <= structureBox.maxX; l++) {
                        BlockPos blockPos5 = new BlockPos(l, k, j);
                        BlockPos blockPos6 = blockPos5.add(blockPos4);
                        BlockPointer blockPointer = new BlockPointer(serverWorld, blockPos5, false);
                        BlockState blockState = blockPointer.getState();
                        if (predicate.test(blockPointer)) {
                            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos5);
                            if (blockEntity != null) {
                                NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
                                list2.add(new CloneCommand.ClonedBlock(blockPos6, blockState, nbtCompound));
                                deque.addLast(blockPos5);
                            } else if (!blockState.isSolidRender(serverWorld, blockPos5) && !blockState.isCube()) {
                                list3.add(new CloneCommand.ClonedBlock(blockPos6, blockState, null));
                                deque.addFirst(blockPos5);
                            } else {
                                list.add(new CloneCommand.ClonedBlock(blockPos6, blockState, null));
                                deque.addLast(blockPos5);
                            }
                        }
                    }
                }
            }

            if (mode == CloneCommand.Mode.MOVE) {
                for (BlockPos blockPos7 : deque) {
                    BlockEntity blockEntity2 = serverWorld.getBlockEntity(blockPos7);
                    if (blockEntity2 instanceof Inventory) {
                        ((Inventory)blockEntity2).clear();
                    }

                    serverWorld.setBlockState(blockPos7, Blocks.BARRIER.defaultState(), 2);
                }

                for (BlockPos blockPos8 : deque) {
                    serverWorld.setBlockState(blockPos8, Blocks.AIR.defaultState(), 3);
                }
            }

            List<CloneCommand.ClonedBlock> list4 = Lists.newArrayList();
            list4.addAll(list);
            list4.addAll(list2);
            list4.addAll(list3);
            List<CloneCommand.ClonedBlock> list5 = Lists.reverse(list4);

            for (CloneCommand.ClonedBlock clonedBlock : list5) {
                BlockEntity blockEntity3 = serverWorld.getBlockEntity(clonedBlock.dstPos);
                if (blockEntity3 instanceof Inventory) {
                    ((Inventory)blockEntity3).clear();
                }

                serverWorld.setBlockState(clonedBlock.dstPos, Blocks.BARRIER.defaultState(), 2);
            }

            int m = 0;

            for (CloneCommand.ClonedBlock clonedBlock2 : list4) {
                if (serverWorld.setBlockState(clonedBlock2.dstPos, clonedBlock2.state, 2)) {
                    m++;
                }
            }

            for (CloneCommand.ClonedBlock clonedBlock3 : list2) {
                BlockEntity blockEntity4 = serverWorld.getBlockEntity(clonedBlock3.dstPos);
                if (clonedBlock3.nbt != null && blockEntity4 != null) {
                    clonedBlock3.nbt.putInt("x", clonedBlock3.dstPos.getX());
                    clonedBlock3.nbt.putInt("y", clonedBlock3.dstPos.getY());
                    clonedBlock3.nbt.putInt("z", clonedBlock3.dstPos.getZ());
                    blockEntity4.readNbt(clonedBlock3.nbt);
                    blockEntity4.markDirty();
                }

                serverWorld.setBlockState(clonedBlock3.dstPos, clonedBlock3.state, 2);
            }

            for (CloneCommand.ClonedBlock clonedBlock4 : list5) {
                serverWorld.onBlockChanged(clonedBlock4.dstPos, clonedBlock4.state.getBlock());
            }

            List<ScheduledTick> list6 = serverWorld.getScheduledTicks(structureBox, false);
            if (list6 != null) {
                for (ScheduledTick scheduledTick : list6) {
                    if (structureBox.contains(scheduledTick.pos)) {
                        BlockPos blockPos9 = scheduledTick.pos.add(blockPos4);
                        serverWorld.loadScheduledTick(
                            blockPos9, scheduledTick.getBlock(), (int)(scheduledTick.time - serverWorld.getData().getTime()), scheduledTick.priority
                        );
                    }
                }
            }

            if (m == 0) {
                throw CLONE_FAILED_EXCEPTION.create();
            }

            commandSourceStack.sendSuccess(new TranslatableText("commands.clone.success", m), true);
            return m;
        } else {
            throw BlockPosArgument.UNLOADED_EXCEPTION.create();
        }
    }

    static class ClonedBlock {
        public final BlockPos dstPos;
        public final BlockState state;
        @Nullable
        public final NbtCompound nbt;

        public ClonedBlock(BlockPos blockPos, BlockState blockState, @Nullable NbtCompound nbtCompound) {
            this.dstPos = blockPos;
            this.state = blockState;
            this.nbt = nbtCompound;
        }
    }

    enum Mode {
        FORCE(true),
        MOVE(true),
        NORMAL(false);

        private final boolean allowOverlap;

        Mode(boolean bl) {
            this.allowOverlap = bl;
        }

        public boolean allowsOverlap() {
            return this.allowOverlap;
        }
    }
}

