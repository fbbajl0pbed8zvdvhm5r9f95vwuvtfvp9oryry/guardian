package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class CloneCommands {
    private static final SimpleCommandExceptionType ERROR_OVERLAP = new SimpleCommandExceptionType(Component.translatable("commands.clone.overlap"));
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
        (object, object2) -> Component.translatableEscape("commands.clone.toobig", object, object2)
    );
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.clone.failed"));
    public static final Predicate<BlockInWorld> FILTER_AIR = blockInWorld -> !blockInWorld.getState().isAir();

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
            Commands.literal("clone")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(beginEndDestinationAndModeSuffix(commandBuildContext, commandContext -> commandContext.getSource().getLevel()))
                .then(
                    Commands.literal("from")
                        .then(
                            Commands.argument("sourceDimension", DimensionArgument.dimension())
                                .then(
                                    beginEndDestinationAndModeSuffix(
                                        commandBuildContext, commandContext -> DimensionArgument.getDimension(commandContext, "sourceDimension")
                                    )
                                )
                        )
                )
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> beginEndDestinationAndModeSuffix(
        CommandBuildContext commandBuildContext, InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> inCommandFunction
    ) {
        return Commands.argument("begin", BlockPosArgument.blockPos())
            .then(
                Commands.argument("end", BlockPosArgument.blockPos())
                    .then(destinationAndStrictSuffix(commandBuildContext, inCommandFunction, commandContext -> commandContext.getSource().getLevel()))
                    .then(
                        Commands.literal("to")
                            .then(
                                Commands.argument("targetDimension", DimensionArgument.dimension())
                                    .then(
                                        destinationAndStrictSuffix(
                                            commandBuildContext,
                                            inCommandFunction,
                                            commandContext -> DimensionArgument.getDimension(commandContext, "targetDimension")
                                        )
                                    )
                            )
                    )
            );
    }

    private static CloneCommands.DimensionAndPosition getLoadedDimensionAndPosition(
        CommandContext<CommandSourceStack> commandContext, ServerLevel serverLevel, String string
    ) throws CommandSyntaxException {
        BlockPos blockPos = BlockPosArgument.getLoadedBlockPos(commandContext, serverLevel, string);
        return new CloneCommands.DimensionAndPosition(serverLevel, blockPos);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> destinationAndStrictSuffix(
        CommandBuildContext commandBuildContext,
        InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> inCommandFunction,
        InCommandFunction<CommandContext<CommandSourceStack>, ServerLevel> inCommandFunction2
    ) {
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction3 = commandContext -> getLoadedDimensionAndPosition(
            commandContext, inCommandFunction.apply(commandContext), "begin"
        );
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction4 = commandContext -> getLoadedDimensionAndPosition(
            commandContext, inCommandFunction.apply(commandContext), "end"
        );
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction5 = commandContext -> getLoadedDimensionAndPosition(
            commandContext, inCommandFunction2.apply(commandContext), "destination"
        );
        return modeSuffix(
                commandBuildContext,
                inCommandFunction3,
                inCommandFunction4,
                inCommandFunction5,
                false,
                Commands.argument("destination", BlockPosArgument.blockPos())
            )
            .then(modeSuffix(commandBuildContext, inCommandFunction3, inCommandFunction4, inCommandFunction5, true, Commands.literal("strict")));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> modeSuffix(
        CommandBuildContext commandBuildContext,
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction,
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction2,
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction3,
        boolean bl,
        ArgumentBuilder<CommandSourceStack, ?> argumentBuilder
    ) {
        return argumentBuilder.executes(
                commandContext -> clone(
                    commandContext.getSource(),
                    inCommandFunction.apply(commandContext),
                    inCommandFunction2.apply(commandContext),
                    inCommandFunction3.apply(commandContext),
                    blockInWorld -> true,
                    CloneCommands.Mode.NORMAL,
                    bl
                )
            )
            .then(
                wrapWithCloneMode(
                    inCommandFunction, inCommandFunction2, inCommandFunction3, commandContext -> blockInWorld -> true, bl, Commands.literal("replace")
                )
            )
            .then(wrapWithCloneMode(inCommandFunction, inCommandFunction2, inCommandFunction3, commandContext -> FILTER_AIR, bl, Commands.literal("masked")))
            .then(
                Commands.literal("filtered")
                    .then(
                        wrapWithCloneMode(
                            inCommandFunction,
                            inCommandFunction2,
                            inCommandFunction3,
                            commandContext -> BlockPredicateArgument.getBlockPredicate(commandContext, "filter"),
                            bl,
                            Commands.argument("filter", BlockPredicateArgument.blockPredicate(commandBuildContext))
                        )
                    )
            );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapWithCloneMode(
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction,
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction2,
        InCommandFunction<CommandContext<CommandSourceStack>, CloneCommands.DimensionAndPosition> inCommandFunction3,
        InCommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> inCommandFunction4,
        boolean bl,
        ArgumentBuilder<CommandSourceStack, ?> argumentBuilder
    ) {
        return argumentBuilder.executes(
                commandContext -> clone(
                    commandContext.getSource(),
                    inCommandFunction.apply(commandContext),
                    inCommandFunction2.apply(commandContext),
                    inCommandFunction3.apply(commandContext),
                    inCommandFunction4.apply(commandContext),
                    CloneCommands.Mode.NORMAL,
                    bl
                )
            )
            .then(
                Commands.literal("force")
                    .executes(
                        commandContext -> clone(
                            commandContext.getSource(),
                            inCommandFunction.apply(commandContext),
                            inCommandFunction2.apply(commandContext),
                            inCommandFunction3.apply(commandContext),
                            inCommandFunction4.apply(commandContext),
                            CloneCommands.Mode.FORCE,
                            bl
                        )
                    )
            )
            .then(
                Commands.literal("move")
                    .executes(
                        commandContext -> clone(
                            commandContext.getSource(),
                            inCommandFunction.apply(commandContext),
                            inCommandFunction2.apply(commandContext),
                            inCommandFunction3.apply(commandContext),
                            inCommandFunction4.apply(commandContext),
                            CloneCommands.Mode.MOVE,
                            bl
                        )
                    )
            )
            .then(
                Commands.literal("normal")
                    .executes(
                        commandContext -> clone(
                            commandContext.getSource(),
                            inCommandFunction.apply(commandContext),
                            inCommandFunction2.apply(commandContext),
                            inCommandFunction3.apply(commandContext),
                            inCommandFunction4.apply(commandContext),
                            CloneCommands.Mode.NORMAL,
                            bl
                        )
                    )
            );
    }

    private static int clone(
        CommandSourceStack commandSourceStack,
        CloneCommands.DimensionAndPosition dimensionAndPosition,
        CloneCommands.DimensionAndPosition dimensionAndPosition2,
        CloneCommands.DimensionAndPosition dimensionAndPosition3,
        Predicate<BlockInWorld> predicate,
        CloneCommands.Mode mode,
        boolean bl
    ) throws CommandSyntaxException {
        BlockPos blockPos = dimensionAndPosition.position();
        BlockPos blockPos2 = dimensionAndPosition2.position();
        BoundingBox boundingBox = BoundingBox.fromCorners(blockPos, blockPos2);
        BlockPos blockPos3 = dimensionAndPosition3.position();
        BlockPos blockPos4 = blockPos3.offset(boundingBox.getLength());
        BoundingBox boundingBox2 = BoundingBox.fromCorners(blockPos3, blockPos4);
        ServerLevel serverLevel = dimensionAndPosition.dimension();
        ServerLevel serverLevel2 = dimensionAndPosition3.dimension();
        if (!mode.canOverlap() && serverLevel == serverLevel2 && boundingBox2.intersects(boundingBox)) {
            throw ERROR_OVERLAP.create();
        }

        int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
        int j = commandSourceStack.getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
        if (i > j) {
            throw ERROR_AREA_TOO_LARGE.create(j, i);
        }

        if (serverLevel.hasChunksAt(blockPos, blockPos2) && serverLevel2.hasChunksAt(blockPos3, blockPos4)) {
            if (serverLevel2.isDebug()) {
                throw ERROR_FAILED.create();
            }

            List<CloneCommands.CloneBlockInfo> list = Lists.newArrayList();
            List<CloneCommands.CloneBlockInfo> list2 = Lists.newArrayList();
            List<CloneCommands.CloneBlockInfo> list3 = Lists.newArrayList();
            Deque<BlockPos> deque = Lists.newLinkedList();
            BlockPos blockPos5 = new BlockPos(
                boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ()
            );

            for (int k = boundingBox.minZ(); k <= boundingBox.maxZ(); k++) {
                for (int l = boundingBox.minY(); l <= boundingBox.maxY(); l++) {
                    for (int m = boundingBox.minX(); m <= boundingBox.maxX(); m++) {
                        BlockPos blockPos6 = new BlockPos(m, l, k);
                        BlockPos blockPos7 = blockPos6.offset(blockPos5);
                        BlockInWorld blockInWorld = new BlockInWorld(serverLevel, blockPos6, false);
                        BlockState blockState = blockInWorld.getState();
                        if (predicate.test(blockInWorld)) {
                            BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos6);
                            if (blockEntity != null) {
                                CloneCommands.CloneBlockEntityInfo cloneBlockEntityInfo = new CloneCommands.CloneBlockEntityInfo(
                                    blockEntity.saveCustomOnly(commandSourceStack.registryAccess()), blockEntity.components()
                                );
                                list2.add(new CloneCommands.CloneBlockInfo(blockPos7, blockState, cloneBlockEntityInfo, serverLevel2.getBlockState(blockPos7)));
                                deque.addLast(blockPos6);
                            } else if (!blockState.isSolidRender() && !blockState.isCollisionShapeFullBlock(serverLevel, blockPos6)) {
                                list3.add(new CloneCommands.CloneBlockInfo(blockPos7, blockState, null, serverLevel2.getBlockState(blockPos7)));
                                deque.addFirst(blockPos6);
                            } else {
                                list.add(new CloneCommands.CloneBlockInfo(blockPos7, blockState, null, serverLevel2.getBlockState(blockPos7)));
                                deque.addLast(blockPos6);
                            }
                        }
                    }
                }
            }

            int n = 2 | (bl ? 816 : 0);
            if (mode == CloneCommands.Mode.MOVE) {
                for (BlockPos blockPos8 : deque) {
                    serverLevel.setBlock(blockPos8, Blocks.BARRIER.defaultBlockState(), n | 816);
                }

                int o = bl ? n : 3;

                for (BlockPos blockPos9 : deque) {
                    serverLevel.setBlock(blockPos9, Blocks.AIR.defaultBlockState(), o);
                }
            }

            List<CloneCommands.CloneBlockInfo> list4 = Lists.newArrayList();
            list4.addAll(list);
            list4.addAll(list2);
            list4.addAll(list3);
            List<CloneCommands.CloneBlockInfo> list5 = Lists.reverse(list4);

            for (CloneCommands.CloneBlockInfo cloneBlockInfo : list5) {
                serverLevel2.setBlock(cloneBlockInfo.pos, Blocks.BARRIER.defaultBlockState(), n | 816);
            }

            int p = 0;

            for (CloneCommands.CloneBlockInfo cloneBlockInfo2 : list4) {
                if (serverLevel2.setBlock(cloneBlockInfo2.pos, cloneBlockInfo2.state, n)) {
                    p++;
                }
            }

            for (CloneCommands.CloneBlockInfo cloneBlockInfo3 : list2) {
                BlockEntity blockEntity2 = serverLevel2.getBlockEntity(cloneBlockInfo3.pos);
                if (cloneBlockInfo3.blockEntityInfo != null && blockEntity2 != null) {
                    blockEntity2.loadCustomOnly(cloneBlockInfo3.blockEntityInfo.tag, serverLevel2.registryAccess());
                    blockEntity2.setComponents(cloneBlockInfo3.blockEntityInfo.components);
                    blockEntity2.setChanged();
                }

                serverLevel2.setBlock(cloneBlockInfo3.pos, cloneBlockInfo3.state, n);
            }

            if (!bl) {
                for (CloneCommands.CloneBlockInfo cloneBlockInfo4 : list5) {
                    serverLevel2.updateNeighboursOnBlockSet(cloneBlockInfo4.pos, cloneBlockInfo4.previousStateAtDestination);
                }
            }

            serverLevel2.getBlockTicks().copyAreaFrom(serverLevel.getBlockTicks(), boundingBox, blockPos5);
            if (p == 0) {
                throw ERROR_FAILED.create();
            }

            int q = p;
            commandSourceStack.sendSuccess(() -> Component.translatable("commands.clone.success", q), true);
            return p;
        } else {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
    }

    record CloneBlockEntityInfo(CompoundTag tag, DataComponentMap components) {
    }

    record CloneBlockInfo(BlockPos pos, BlockState state, @Nullable CloneCommands.CloneBlockEntityInfo blockEntityInfo, BlockState previousStateAtDestination) {
    }

    record DimensionAndPosition(ServerLevel dimension, BlockPos position) {
    }

    enum Mode {
        FORCE(true),
        MOVE(true),
        NORMAL(false);

        private final boolean canOverlap;

        Mode(final boolean bl) {
            this.canOverlap = bl;
        }

        public boolean canOverlap() {
            return this.canOverlap;
        }
    }
}

