package net.minecraft.server.command;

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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.BlockPredicateArgumentType;
import net.minecraft.command.argument.DimensionArgumentType;
import net.minecraft.component.ComponentMap;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;

public class CloneCommand {
    private static final SimpleCommandExceptionType OVERLAP_EXCEPTION = new SimpleCommandExceptionType(Text.translatable("commands.clone.overlap"));
    private static final Dynamic2CommandExceptionType TOO_BIG_EXCEPTION = new Dynamic2CommandExceptionType(
        (maxCount, count) -> Text.stringifiedTranslatable("commands.clone.toobig", maxCount, count)
    );
    private static final SimpleCommandExceptionType FAILED_EXCEPTION = new SimpleCommandExceptionType(Text.translatable("commands.clone.failed"));
    public static final Predicate<CachedBlockPosition> IS_AIR_PREDICATE = pos -> !pos.getBlockState().isAir();

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess commandRegistryAccess) {
        dispatcher.register(
            CommandManager.literal("clone")
                .requires(source -> source.hasPermissionLevel(2))
                .then(createSourceArgs(commandRegistryAccess, context -> context.getSource().getWorld()))
                .then(
                    CommandManager.literal("from")
                        .then(
                            CommandManager.argument("sourceDimension", DimensionArgumentType.dimension())
                                .then(
                                    createSourceArgs(commandRegistryAccess, context -> DimensionArgumentType.getDimensionArgument(context, "sourceDimension"))
                                )
                        )
                )
        );
    }

    private static ArgumentBuilder<ServerCommandSource, ?> createSourceArgs(
        CommandRegistryAccess commandRegistryAccess, CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, ServerWorld> worldGetter
    ) {
        return CommandManager.argument("begin", BlockPosArgumentType.blockPos())
            .then(
                CommandManager.argument("end", BlockPosArgumentType.blockPos())
                    .then(createDestinationArgs(commandRegistryAccess, worldGetter, context -> context.getSource().getWorld()))
                    .then(
                        CommandManager.literal("to")
                            .then(
                                CommandManager.argument("targetDimension", DimensionArgumentType.dimension())
                                    .then(
                                        createDestinationArgs(
                                            commandRegistryAccess,
                                            worldGetter,
                                            context -> DimensionArgumentType.getDimensionArgument(context, "targetDimension")
                                        )
                                    )
                            )
                    )
            );
    }

    private static CloneCommand.DimensionalPos createDimensionalPos(CommandContext<ServerCommandSource> context, ServerWorld world, String name) throws CommandSyntaxException {
        BlockPos blockPos = BlockPosArgumentType.getLoadedBlockPos(context, world, name);
        return new CloneCommand.DimensionalPos(world, blockPos);
    }

    private static ArgumentBuilder<ServerCommandSource, ?> createDestinationArgs(
        CommandRegistryAccess registries,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, ServerWorld> currentWorldGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, ServerWorld> targetWorldGetter
    ) {
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> argumentGetter = context -> createDimensionalPos(
            context, currentWorldGetter.apply(context), "begin"
        );
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> argumentGetter2 = context -> createDimensionalPos(
            context, currentWorldGetter.apply(context), "end"
        );
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> argumentGetter3 = context -> createDimensionalPos(
            context, targetWorldGetter.apply(context), "destination"
        );
        return appendMode(
                registries, argumentGetter, argumentGetter2, argumentGetter3, false, CommandManager.argument("destination", BlockPosArgumentType.blockPos())
            )
            .then(appendMode(registries, argumentGetter, argumentGetter2, argumentGetter3, true, CommandManager.literal("strict")));
    }

    private static ArgumentBuilder<ServerCommandSource, ?> appendMode(
        CommandRegistryAccess registries,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> beginPosGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> endPosGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> destinationPosGetter,
        boolean strict,
        ArgumentBuilder<ServerCommandSource, ?> builder
    ) {
        return builder.executes(
                context -> execute(
                    context.getSource(),
                    beginPosGetter.apply(context),
                    endPosGetter.apply(context),
                    destinationPosGetter.apply(context),
                    pos -> true,
                    CloneCommand.Mode.NORMAL,
                    strict
                )
            )
            .then(createModeArgs(beginPosGetter, endPosGetter, destinationPosGetter, context -> pos -> true, strict, CommandManager.literal("replace")))
            .then(createModeArgs(beginPosGetter, endPosGetter, destinationPosGetter, context -> IS_AIR_PREDICATE, strict, CommandManager.literal("masked")))
            .then(
                CommandManager.literal("filtered")
                    .then(
                        createModeArgs(
                            beginPosGetter,
                            endPosGetter,
                            destinationPosGetter,
                            context -> BlockPredicateArgumentType.getBlockPredicate(context, "filter"),
                            strict,
                            CommandManager.argument("filter", BlockPredicateArgumentType.blockPredicate(registries))
                        )
                    )
            );
    }

    private static ArgumentBuilder<ServerCommandSource, ?> createModeArgs(
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> beginPosGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> endPosGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, CloneCommand.DimensionalPos> destinationPosGetter,
        CloneCommand.ArgumentGetter<CommandContext<ServerCommandSource>, Predicate<CachedBlockPosition>> filterGetter,
        boolean strict,
        ArgumentBuilder<ServerCommandSource, ?> builder
    ) {
        return builder.executes(
                context -> execute(
                    context.getSource(),
                    beginPosGetter.apply(context),
                    endPosGetter.apply(context),
                    destinationPosGetter.apply(context),
                    filterGetter.apply(context),
                    CloneCommand.Mode.NORMAL,
                    strict
                )
            )
            .then(
                CommandManager.literal("force")
                    .executes(
                        context -> execute(
                            context.getSource(),
                            beginPosGetter.apply(context),
                            endPosGetter.apply(context),
                            destinationPosGetter.apply(context),
                            filterGetter.apply(context),
                            CloneCommand.Mode.FORCE,
                            strict
                        )
                    )
            )
            .then(
                CommandManager.literal("move")
                    .executes(
                        context -> execute(
                            context.getSource(),
                            beginPosGetter.apply(context),
                            endPosGetter.apply(context),
                            destinationPosGetter.apply(context),
                            filterGetter.apply(context),
                            CloneCommand.Mode.MOVE,
                            strict
                        )
                    )
            )
            .then(
                CommandManager.literal("normal")
                    .executes(
                        context -> execute(
                            context.getSource(),
                            beginPosGetter.apply(context),
                            endPosGetter.apply(context),
                            destinationPosGetter.apply(context),
                            filterGetter.apply(context),
                            CloneCommand.Mode.NORMAL,
                            strict
                        )
                    )
            );
    }

    private static int execute(
        ServerCommandSource source,
        CloneCommand.DimensionalPos begin,
        CloneCommand.DimensionalPos end,
        CloneCommand.DimensionalPos destination,
        Predicate<CachedBlockPosition> filter,
        CloneCommand.Mode mode,
        boolean strict
    ) throws CommandSyntaxException {
        BlockPos blockPos = begin.position();
        BlockPos blockPos2 = end.position();
        BlockBox blockBox = BlockBox.create(blockPos, blockPos2);
        BlockPos blockPos3 = destination.position();
        BlockPos blockPos4 = blockPos3.add(blockBox.getDimensions());
        BlockBox blockBox2 = BlockBox.create(blockPos3, blockPos4);
        ServerWorld serverWorld = begin.dimension();
        ServerWorld serverWorld2 = destination.dimension();
        if (!mode.allowsOverlap() && serverWorld == serverWorld2 && blockBox2.intersects(blockBox)) {
            throw OVERLAP_EXCEPTION.create();
        }

        int i = blockBox.getBlockCountX() * blockBox.getBlockCountY() * blockBox.getBlockCountZ();
        int j = source.getWorld().getGameRules().getInt(GameRules.COMMAND_MODIFICATION_BLOCK_LIMIT);
        if (i > j) {
            throw TOO_BIG_EXCEPTION.create(j, i);
        }

        if (serverWorld.isRegionLoaded(blockPos, blockPos2) && serverWorld2.isRegionLoaded(blockPos3, blockPos4)) {
            if (serverWorld2.isDebugWorld()) {
                throw FAILED_EXCEPTION.create();
            }

            List<CloneCommand.BlockInfo> list = Lists.newArrayList();
            List<CloneCommand.BlockInfo> list2 = Lists.newArrayList();
            List<CloneCommand.BlockInfo> list3 = Lists.newArrayList();
            Deque<BlockPos> deque = Lists.newLinkedList();
            BlockPos blockPos5 = new BlockPos(
                blockBox2.getMinX() - blockBox.getMinX(), blockBox2.getMinY() - blockBox.getMinY(), blockBox2.getMinZ() - blockBox.getMinZ()
            );

            for (int k = blockBox.getMinZ(); k <= blockBox.getMaxZ(); k++) {
                for (int l = blockBox.getMinY(); l <= blockBox.getMaxY(); l++) {
                    for (int m = blockBox.getMinX(); m <= blockBox.getMaxX(); m++) {
                        BlockPos blockPos6 = new BlockPos(m, l, k);
                        BlockPos blockPos7 = blockPos6.add(blockPos5);
                        CachedBlockPosition cachedBlockPosition = new CachedBlockPosition(serverWorld, blockPos6, false);
                        BlockState blockState = cachedBlockPosition.getBlockState();
                        if (filter.test(cachedBlockPosition)) {
                            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos6);
                            if (blockEntity != null) {
                                CloneCommand.BlockEntityInfo blockEntityInfo = new CloneCommand.BlockEntityInfo(
                                    blockEntity.createComponentlessNbt(source.getRegistryManager()), blockEntity.getComponents()
                                );
                                list2.add(new CloneCommand.BlockInfo(blockPos7, blockState, blockEntityInfo));
                                deque.addLast(blockPos6);
                            } else if (!blockState.isOpaqueFullCube() && !blockState.isFullCube(serverWorld, blockPos6)) {
                                list3.add(new CloneCommand.BlockInfo(blockPos7, blockState, null));
                                deque.addFirst(blockPos6);
                            } else {
                                list.add(new CloneCommand.BlockInfo(blockPos7, blockState, null));
                                deque.addLast(blockPos6);
                            }
                        }
                    }
                }
            }

            int n = Block.NOTIFY_LISTENERS | (strict ? Block.FORCE_STATE | Block.SKIP_DROPS | Block.SKIP_CALLBACKS : 0);
            if (mode == CloneCommand.Mode.MOVE) {
                for (BlockPos blockPos8 : deque) {
                    serverWorld.setBlockState(blockPos8, Blocks.BARRIER.getDefaultState(), n | Block.FORCE_STATE | Block.SKIP_DROPS | Block.SKIP_CALLBACKS);
                }

                int o = strict ? n : Block.NOTIFY_ALL;

                for (BlockPos blockPos9 : deque) {
                    serverWorld.setBlockState(blockPos9, Blocks.AIR.getDefaultState(), o);
                }
            }

            List<CloneCommand.BlockInfo> list4 = Lists.newArrayList();
            list4.addAll(list);
            list4.addAll(list2);
            list4.addAll(list3);
            List<CloneCommand.BlockInfo> list5 = Lists.reverse(list4);

            for (CloneCommand.BlockInfo blockInfo : list5) {
                serverWorld2.setBlockState(blockInfo.pos, Blocks.BARRIER.getDefaultState(), n | Block.FORCE_STATE | Block.SKIP_DROPS | Block.SKIP_CALLBACKS);
            }

            int p = 0;

            for (CloneCommand.BlockInfo blockInfo2 : list4) {
                if (serverWorld2.setBlockState(blockInfo2.pos, blockInfo2.state, n)) {
                    p++;
                }
            }

            for (CloneCommand.BlockInfo blockInfo3 : list2) {
                BlockEntity blockEntity2 = serverWorld2.getBlockEntity(blockInfo3.pos);
                if (blockInfo3.blockEntityInfo != null && blockEntity2 != null) {
                    blockEntity2.readComponentlessNbt(blockInfo3.blockEntityInfo.nbt, serverWorld2.getRegistryManager());
                    blockEntity2.setComponents(blockInfo3.blockEntityInfo.components);
                    blockEntity2.markDirty();
                }

                serverWorld2.setBlockState(blockInfo3.pos, blockInfo3.state, n);
            }

            if (!strict) {
                for (CloneCommand.BlockInfo blockInfo4 : list5) {
                    serverWorld2.updateNeighbors(blockInfo4.pos, blockInfo4.state.getBlock());
                }
            }

            serverWorld2.getBlockTickScheduler().scheduleTicks(serverWorld.getBlockTickScheduler(), blockBox, blockPos5);
            if (p == 0) {
                throw FAILED_EXCEPTION.create();
            }

            int q = p;
            source.sendFeedback(() -> Text.translatable("commands.clone.success", q), true);
            return p;
        } else {
            throw BlockPosArgumentType.UNLOADED_EXCEPTION.create();
        }
    }

    @FunctionalInterface
    interface ArgumentGetter<T, R> {
        R apply(T value) throws CommandSyntaxException;
    }

    record BlockEntityInfo(NbtCompound nbt, ComponentMap components) {
    }

    record BlockInfo(BlockPos pos, BlockState state, @Nullable CloneCommand.BlockEntityInfo blockEntityInfo) {
    }

    record DimensionalPos(ServerWorld dimension, BlockPos position) {
    }

    enum Mode {
        FORCE(true),
        MOVE(true),
        NORMAL(false);

        private final boolean allowsOverlap;

        Mode(final boolean allowsOverlap) {
            this.allowsOverlap = allowsOverlap;
        }

        public boolean allowsOverlap() {
            return this.allowsOverlap;
        }
    }
}

