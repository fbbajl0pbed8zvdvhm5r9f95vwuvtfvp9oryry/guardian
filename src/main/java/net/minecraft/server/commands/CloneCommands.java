package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Deque;
import java.util.Iterator;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class CloneCommands {
    private static final SimpleCommandExceptionType ERROR_OVERLAP = new SimpleCommandExceptionType(Component.translatable("commands.clone.overlap"));
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((object, object2) -> {
        return Component.translatableEscape("commands.clone.toobig", object, object2);
    });
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.clone.failed"));
    public static final Predicate<BlockInWorld> FILTER_AIR = (blockInWorld) -> {
        return !blockInWorld.getState().isAir();
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("clone").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(beginEndDestinationAndModeSuffix(commandBuildContext, (commandContext) -> {
            return ((CommandSourceStack)commandContext.getSource()).getLevel();
        }))).then(Commands.literal("from").then(Commands.argument("sourceDimension", DimensionArgument.dimension()).then(beginEndDestinationAndModeSuffix(commandBuildContext, (commandContext) -> {
            return DimensionArgument.getDimension(commandContext, "sourceDimension");
        })))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> beginEndDestinationAndModeSuffix(CommandBuildContext commandBuildContext, CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> commandFunction) {
        return Commands.argument("begin", BlockPosArgument.blockPos()).then(((RequiredArgumentBuilder)Commands.argument("end", BlockPosArgument.blockPos()).then(destinationAndModeSuffix(commandBuildContext, commandFunction, (commandContext) -> {
            return ((CommandSourceStack)commandContext.getSource()).getLevel();
        }))).then(Commands.literal("to").then(Commands.argument("targetDimension", DimensionArgument.dimension()).then(destinationAndModeSuffix(commandBuildContext, commandFunction, (commandContext) -> {
            return DimensionArgument.getDimension(commandContext, "targetDimension");
        })))));
    }

    private static DimensionAndPosition getLoadedDimensionAndPosition(CommandContext<CommandSourceStack> commandContext, ServerLevel serverLevel, String string) throws CommandSyntaxException {
        BlockPos blockPos = BlockPosArgument.getLoadedBlockPos(commandContext, serverLevel, string);
        return new DimensionAndPosition(serverLevel, blockPos);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> destinationAndModeSuffix(CommandBuildContext commandBuildContext, CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> commandFunction, CommandFunction<CommandContext<CommandSourceStack>, ServerLevel> commandFunction2) {
        CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction3 = (commandContext) -> {
            return getLoadedDimensionAndPosition(commandContext, (ServerLevel)commandFunction.apply(commandContext), "begin");
        };
        CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction4 = (commandContext) -> {
            return getLoadedDimensionAndPosition(commandContext, (ServerLevel)commandFunction.apply(commandContext), "end");
        };
        CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction5 = (commandContext) -> {
            return getLoadedDimensionAndPosition(commandContext, (ServerLevel)commandFunction2.apply(commandContext), "destination");
        };
        return ((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("destination", BlockPosArgument.blockPos()).executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction3.apply(commandContext), (DimensionAndPosition)commandFunction4.apply(commandContext), (DimensionAndPosition)commandFunction5.apply(commandContext), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.NORMAL);
        })).then(wrapWithCloneMode(commandFunction3, commandFunction4, commandFunction5, (commandContext) -> {
            return (blockInWorld) -> {
                return true;
            };
        }, Commands.literal("replace").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction3.apply(commandContext), (DimensionAndPosition)commandFunction4.apply(commandContext), (DimensionAndPosition)commandFunction5.apply(commandContext), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.NORMAL);
        })))).then(wrapWithCloneMode(commandFunction3, commandFunction4, commandFunction5, (commandContext) -> {
            return FILTER_AIR;
        }, Commands.literal("masked").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction3.apply(commandContext), (DimensionAndPosition)commandFunction4.apply(commandContext), (DimensionAndPosition)commandFunction5.apply(commandContext), FILTER_AIR, CloneCommands.Mode.NORMAL);
        })))).then(Commands.literal("filtered").then(wrapWithCloneMode(commandFunction3, commandFunction4, commandFunction5, (commandContext) -> {
            return BlockPredicateArgument.getBlockPredicate(commandContext, "filter");
        }, Commands.argument("filter", BlockPredicateArgument.blockPredicate(commandBuildContext)).executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction3.apply(commandContext), (DimensionAndPosition)commandFunction4.apply(commandContext), (DimensionAndPosition)commandFunction5.apply(commandContext), BlockPredicateArgument.getBlockPredicate(commandContext, "filter"), CloneCommands.Mode.NORMAL);
        }))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapWithCloneMode(CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction, CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction2, CommandFunction<CommandContext<CommandSourceStack>, DimensionAndPosition> commandFunction3, CommandFunction<CommandContext<CommandSourceStack>, Predicate<BlockInWorld>> commandFunction4, ArgumentBuilder<CommandSourceStack, ?> argumentBuilder) {
        return argumentBuilder.then(Commands.literal("force").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction.apply(commandContext), (DimensionAndPosition)commandFunction2.apply(commandContext), (DimensionAndPosition)commandFunction3.apply(commandContext), (Predicate)commandFunction4.apply(commandContext), CloneCommands.Mode.FORCE);
        })).then(Commands.literal("move").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction.apply(commandContext), (DimensionAndPosition)commandFunction2.apply(commandContext), (DimensionAndPosition)commandFunction3.apply(commandContext), (Predicate)commandFunction4.apply(commandContext), CloneCommands.Mode.MOVE);
        })).then(Commands.literal("normal").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), (DimensionAndPosition)commandFunction.apply(commandContext), (DimensionAndPosition)commandFunction2.apply(commandContext), (DimensionAndPosition)commandFunction3.apply(commandContext), (Predicate)commandFunction4.apply(commandContext), CloneCommands.Mode.NORMAL);
        }));
    }

    private static int clone(CommandSourceStack commandSourceStack, DimensionAndPosition dimensionAndPosition, DimensionAndPosition dimensionAndPosition2, DimensionAndPosition dimensionAndPosition3, Predicate<BlockInWorld> predicate, Mode mode) throws CommandSyntaxException {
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
        } else {
            int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
            int j = commandSourceStack.getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
            if (i > j) {
                throw ERROR_AREA_TOO_LARGE.create(j, i);
            } else if (serverLevel.hasChunksAt(blockPos, blockPos2) && serverLevel2.hasChunksAt(blockPos3, blockPos4)) {
                List<CloneBlockInfo> list = Lists.newArrayList();
                List<CloneBlockInfo> list2 = Lists.newArrayList();
                List<CloneBlockInfo> list3 = Lists.newArrayList();
                Deque<BlockPos> deque = Lists.newLinkedList();
                BlockPos blockPos5 = new BlockPos(boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ());

                int n;
                for(int k = boundingBox.minZ(); k <= boundingBox.maxZ(); ++k) {
                    for(int l = boundingBox.minY(); l <= boundingBox.maxY(); ++l) {
                        for(n = boundingBox.minX(); n <= boundingBox.maxX(); ++n) {
                            BlockPos blockPos6 = new BlockPos(n, l, k);
                            BlockPos blockPos7 = blockPos6.offset(blockPos5);
                            BlockInWorld blockInWorld = new BlockInWorld(serverLevel, blockPos6, false);
                            BlockState blockState = blockInWorld.getState();
                            if (predicate.test(blockInWorld)) {
                                BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos6);
                                if (blockEntity != null) {
                                    CompoundTag compoundTag = blockEntity.saveWithoutMetadata();
                                    list2.add(new CloneBlockInfo(blockPos7, blockState, compoundTag));
                                    deque.addLast(blockPos6);
                                } else if (!blockState.isSolidRender(serverLevel, blockPos6) && !blockState.isCollisionShapeFullBlock(serverLevel, blockPos6)) {
                                    list3.add(new CloneBlockInfo(blockPos7, blockState, (CompoundTag)null));
                                    deque.addFirst(blockPos6);
                                } else {
                                    list.add(new CloneBlockInfo(blockPos7, blockState, (CompoundTag)null));
                                    deque.addLast(blockPos6);
                                }
                            }
                        }
                    }
                }

                if (mode == CloneCommands.Mode.MOVE) {
                    Iterator var30 = deque.iterator();

                    BlockPos blockPos9;
                    while(var30.hasNext()) {
                        blockPos9 = (BlockPos)var30.next();
                        BlockEntity blockEntity2 = serverLevel.getBlockEntity(blockPos9);
                        Clearable.tryClear(blockEntity2);
                        serverLevel.setBlock(blockPos9, Blocks.BARRIER.defaultBlockState(), 2);
                    }

                    var30 = deque.iterator();

                    while(var30.hasNext()) {
                        blockPos9 = (BlockPos)var30.next();
                        serverLevel.setBlock(blockPos9, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                List<CloneBlockInfo> list4 = Lists.newArrayList();
                list4.addAll(list);
                list4.addAll(list2);
                list4.addAll(list3);
                List<CloneBlockInfo> list5 = Lists.reverse(list4);
                Iterator var35 = list5.iterator();

                while(var35.hasNext()) {
                    CloneBlockInfo cloneBlockInfo = (CloneBlockInfo)var35.next();
                    BlockEntity blockEntity3 = serverLevel2.getBlockEntity(cloneBlockInfo.pos);
                    Clearable.tryClear(blockEntity3);
                    serverLevel2.setBlock(cloneBlockInfo.pos, Blocks.BARRIER.defaultBlockState(), 2);
                }

                n = 0;
                Iterator var37 = list4.iterator();

                CloneBlockInfo cloneBlockInfo4;
                while(var37.hasNext()) {
                    cloneBlockInfo4 = (CloneBlockInfo)var37.next();
                    if (serverLevel2.setBlock(cloneBlockInfo4.pos, cloneBlockInfo4.state, 2)) {
                        ++n;
                    }
                }

                for(var37 = list2.iterator(); var37.hasNext(); serverLevel2.setBlock(cloneBlockInfo4.pos, cloneBlockInfo4.state, 2)) {
                    cloneBlockInfo4 = (CloneBlockInfo)var37.next();
                    BlockEntity blockEntity4 = serverLevel2.getBlockEntity(cloneBlockInfo4.pos);
                    if (cloneBlockInfo4.tag != null && blockEntity4 != null) {
                        blockEntity4.load(cloneBlockInfo4.tag);
                        blockEntity4.setChanged();
                    }
                }

                var37 = list5.iterator();

                while(var37.hasNext()) {
                    cloneBlockInfo4 = (CloneBlockInfo)var37.next();
                    serverLevel2.blockUpdated(cloneBlockInfo4.pos, cloneBlockInfo4.state.getBlock());
                }

                serverLevel2.getBlockTicks().copyAreaFrom(serverLevel.getBlockTicks(), boundingBox, blockPos5);
                if (n == 0) {
                    throw ERROR_FAILED.create();
                } else {
                    commandSourceStack.sendSuccess(() -> {
                        return Component.translatable("commands.clone.success", n);
                    }, true);
                    return n;
                }
            } else {
                throw BlockPosArgument.ERROR_NOT_LOADED.create();
            }
        }
    }

    @FunctionalInterface
    interface CommandFunction<T, R> {
        R apply(T var1) throws CommandSyntaxException;
    }

    private static record DimensionAndPosition(ServerLevel dimension, BlockPos position) {
        DimensionAndPosition(ServerLevel serverLevel, BlockPos blockPos) {
            this.dimension = serverLevel;
            this.position = blockPos;
        }

        public ServerLevel dimension() {
            return this.dimension;
        }

        public BlockPos position() {
            return this.position;
        }
    }

    private static enum Mode {
        FORCE(true),
        MOVE(true),
        NORMAL(false);

        private final boolean canOverlap;

        private Mode(boolean bl) {
            this.canOverlap = bl;
        }

        public boolean canOverlap() {
            return this.canOverlap;
        }
    }

    private static class CloneBlockInfo {
        public final BlockPos pos;
        public final BlockState state;
        @Nullable
        public final CompoundTag tag;

        public CloneBlockInfo(BlockPos blockPos, BlockState blockState, @Nullable CompoundTag compoundTag) {
            this.pos = blockPos;
            this.state = blockState;
            this.tag = compoundTag;
        }
    }
}

