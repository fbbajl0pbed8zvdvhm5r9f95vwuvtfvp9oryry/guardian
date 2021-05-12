package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class CloneCommands {
    private static final int MAX_CLONE_AREA = 32768;
    private static final SimpleCommandExceptionType ERROR_OVERLAP = new SimpleCommandExceptionType(new TranslatableComponent("commands.clone.overlap"));
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((object, object2) -> {
        return new TranslatableComponent("commands.clone.toobig", new Object[]{object, object2});
    });
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.clone.failed"));
    public static final Predicate<BlockInWorld> FILTER_AIR = (blockInWorld) -> {
        return !blockInWorld.getState().isAir();
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("clone").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("begin", BlockPosArgument.blockPos()).then(Commands.argument("end", BlockPosArgument.blockPos()).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("destination", BlockPosArgument.blockPos()).executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.NORMAL);
        })).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("replace").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.NORMAL);
        })).then(Commands.literal("force").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.FORCE);
        }))).then(Commands.literal("move").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.MOVE);
        }))).then(Commands.literal("normal").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), (blockInWorld) -> {
                return true;
            }, CloneCommands.Mode.NORMAL);
        })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("masked").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), FILTER_AIR, CloneCommands.Mode.NORMAL);
        })).then(Commands.literal("force").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), FILTER_AIR, CloneCommands.Mode.FORCE);
        }))).then(Commands.literal("move").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), FILTER_AIR, CloneCommands.Mode.MOVE);
        }))).then(Commands.literal("normal").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), FILTER_AIR, CloneCommands.Mode.NORMAL);
        })))).then(Commands.literal("filtered").then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("filter", BlockPredicateArgument.blockPredicate()).executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), BlockPredicateArgument.getBlockPredicate(commandContext, "filter"), CloneCommands.Mode.NORMAL);
        })).then(Commands.literal("force").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), BlockPredicateArgument.getBlockPredicate(commandContext, "filter"), CloneCommands.Mode.FORCE);
        }))).then(Commands.literal("move").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), BlockPredicateArgument.getBlockPredicate(commandContext, "filter"), CloneCommands.Mode.MOVE);
        }))).then(Commands.literal("normal").executes((commandContext) -> {
            return clone((CommandSourceStack)commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "begin"), BlockPosArgument.getLoadedBlockPos(commandContext, "end"), BlockPosArgument.getLoadedBlockPos(commandContext, "destination"), BlockPredicateArgument.getBlockPredicate(commandContext, "filter"), CloneCommands.Mode.NORMAL);
        }))))))));
    }

    private static int clone(CommandSourceStack commandSourceStack, BlockPos blockPos, BlockPos blockPos2, BlockPos blockPos3, Predicate<BlockInWorld> predicate, Mode mode) throws CommandSyntaxException {
        BoundingBox boundingBox = BoundingBox.fromCorners(blockPos, blockPos2);
        BlockPos blockPos4 = blockPos3.offset(boundingBox.getLength());
        BoundingBox boundingBox2 = BoundingBox.fromCorners(blockPos3, blockPos4);
        if (!mode.canOverlap() && boundingBox2.intersects(boundingBox)) {
            throw ERROR_OVERLAP.create();
        } else {
            int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
            if (i > 32768) {
                throw ERROR_AREA_TOO_LARGE.create(32768, i);
            } else {
                ServerLevel serverLevel = commandSourceStack.getLevel();
                if (serverLevel.hasChunksAt(blockPos, blockPos2) && serverLevel.hasChunksAt(blockPos3, blockPos4)) {
                    List<CloneBlockInfo> list = Lists.newArrayList();
                    List<CloneBlockInfo> list2 = Lists.newArrayList();
                    List<CloneBlockInfo> list3 = Lists.newArrayList();
                    Deque<BlockPos> deque = Lists.newLinkedList();
                    BlockPos blockPos5 = new BlockPos(boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ());

                    int m;
                    for(int j = boundingBox.minZ(); j <= boundingBox.maxZ(); ++j) {
                        for(int k = boundingBox.minY(); k <= boundingBox.maxY(); ++k) {
                            for(m = boundingBox.minX(); m <= boundingBox.maxX(); ++m) {
                                BlockPos blockPos6 = new BlockPos(m, k, j);
                                BlockPos blockPos7 = blockPos6.offset(blockPos5);
                                BlockInWorld blockInWorld = new BlockInWorld(serverLevel, blockPos6, false);
                                BlockState blockState = blockInWorld.getState();
                                if (predicate.test(blockInWorld)) {
                                    BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos6);
                                    if (blockEntity != null) {
                                        CompoundTag compoundTag = blockEntity.save(new CompoundTag());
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
                        Iterator var25 = deque.iterator();

                        BlockPos blockPos9;
                        while(var25.hasNext()) {
                            blockPos9 = (BlockPos)var25.next();
                            BlockEntity blockEntity2 = serverLevel.getBlockEntity(blockPos9);
                            Clearable.tryClear(blockEntity2);
                            serverLevel.setBlock(blockPos9, Blocks.BARRIER.defaultBlockState(), 2);
                        }

                        var25 = deque.iterator();

                        while(var25.hasNext()) {
                            blockPos9 = (BlockPos)var25.next();
                            serverLevel.setBlock(blockPos9, Blocks.AIR.defaultBlockState(), 3);
                        }
                    }

                    List<CloneBlockInfo> list4 = Lists.newArrayList();
                    list4.addAll(list);
                    list4.addAll(list2);
                    list4.addAll(list3);
                    List<CloneBlockInfo> list5 = Lists.reverse(list4);
                    Iterator var30 = list5.iterator();

                    while(var30.hasNext()) {
                        CloneBlockInfo cloneBlockInfo = (CloneBlockInfo)var30.next();
                        BlockEntity blockEntity3 = serverLevel.getBlockEntity(cloneBlockInfo.pos);
                        Clearable.tryClear(blockEntity3);
                        serverLevel.setBlock(cloneBlockInfo.pos, Blocks.BARRIER.defaultBlockState(), 2);
                    }

                    m = 0;
                    Iterator var32 = list4.iterator();

                    CloneBlockInfo cloneBlockInfo4;
                    while(var32.hasNext()) {
                        cloneBlockInfo4 = (CloneBlockInfo)var32.next();
                        if (serverLevel.setBlock(cloneBlockInfo4.pos, cloneBlockInfo4.state, 2)) {
                            ++m;
                        }
                    }

                    for(var32 = list2.iterator(); var32.hasNext(); serverLevel.setBlock(cloneBlockInfo4.pos, cloneBlockInfo4.state, 2)) {
                        cloneBlockInfo4 = (CloneBlockInfo)var32.next();
                        BlockEntity blockEntity4 = serverLevel.getBlockEntity(cloneBlockInfo4.pos);
                        if (cloneBlockInfo4.tag != null && blockEntity4 != null) {
                            cloneBlockInfo4.tag.putInt("x", cloneBlockInfo4.pos.getX());
                            cloneBlockInfo4.tag.putInt("y", cloneBlockInfo4.pos.getY());
                            cloneBlockInfo4.tag.putInt("z", cloneBlockInfo4.pos.getZ());
                            blockEntity4.load(cloneBlockInfo4.tag);
                            blockEntity4.setChanged();
                        }
                    }

                    var32 = list5.iterator();

                    while(var32.hasNext()) {
                        cloneBlockInfo4 = (CloneBlockInfo)var32.next();
                        serverLevel.blockUpdated(cloneBlockInfo4.pos, cloneBlockInfo4.state.getBlock());
                    }

                    serverLevel.getBlockTicks().copy(boundingBox, blockPos5);
                    if (m == 0) {
                        throw ERROR_FAILED.create();
                    } else {
                        commandSourceStack.sendSuccess(new TranslatableComponent("commands.clone.success", new Object[]{m}), true);
                        return m;
                    }
                } else {
                    throw BlockPosArgument.ERROR_NOT_LOADED.create();
                }
            }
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

