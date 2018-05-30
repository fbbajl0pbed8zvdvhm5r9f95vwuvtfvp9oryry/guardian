package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.command.argument.BlockArgument;
import net.minecraft.command.argument.BlockInput;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.BlockPredicateArgument;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class FillCommand {
    private static final Dynamic2CommandExceptionType AREA_TOO_LARGE_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.fill.toobig", object, object2)
    );
    private static final BlockInput HOLLOW_CORE = new BlockInput(Blocks.AIR.defaultState(), Collections.emptySet(), null);
    private static final SimpleCommandExceptionType NOTHING_HAPPENED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.fill.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("fill")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("from", BlockPosArgument.blockPos())
                        .then(
                            CommandManager.argument("to", BlockPosArgument.blockPos())
                                .then(
                                    CommandManager.argument("block", BlockArgument.block())
                                        .executes(
                                            commandContext -> fillBlocks(
                                                commandContext.getSource(),
                                                new StructureBox(
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                ),
                                                BlockArgument.getBlock(commandContext, "block"),
                                                FillCommand.Mode.REPLACE,
                                                null
                                            )
                                        )
                                        .then(
                                            CommandManager.literal("replace")
                                                .executes(
                                                    commandContext -> fillBlocks(
                                                        commandContext.getSource(),
                                                        new StructureBox(
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                        ),
                                                        BlockArgument.getBlock(commandContext, "block"),
                                                        FillCommand.Mode.REPLACE,
                                                        null
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("filter", BlockPredicateArgument.blockPredicate())
                                                        .executes(
                                                            commandContext -> fillBlocks(
                                                                commandContext.getSource(),
                                                                new StructureBox(
                                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                                ),
                                                                BlockArgument.getBlock(commandContext, "block"),
                                                                FillCommand.Mode.REPLACE,
                                                                BlockPredicateArgument.getBlockPredicate(commandContext, "filter")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("keep")
                                                .executes(
                                                    commandContext -> fillBlocks(
                                                        commandContext.getSource(),
                                                        new StructureBox(
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                        ),
                                                        BlockArgument.getBlock(commandContext, "block"),
                                                        FillCommand.Mode.REPLACE,
                                                        blockPointer -> blockPointer.getWorld().isAir(blockPointer.getPos())
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("outline")
                                                .executes(
                                                    commandContext -> fillBlocks(
                                                        commandContext.getSource(),
                                                        new StructureBox(
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                        ),
                                                        BlockArgument.getBlock(commandContext, "block"),
                                                        FillCommand.Mode.OUTLINE,
                                                        null
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hollow")
                                                .executes(
                                                    commandContext -> fillBlocks(
                                                        commandContext.getSource(),
                                                        new StructureBox(
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                        ),
                                                        BlockArgument.getBlock(commandContext, "block"),
                                                        FillCommand.Mode.HOLLOW,
                                                        null
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("destroy")
                                                .executes(
                                                    commandContext -> fillBlocks(
                                                        commandContext.getSource(),
                                                        new StructureBox(
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "from"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "to")
                                                        ),
                                                        BlockArgument.getBlock(commandContext, "block"),
                                                        FillCommand.Mode.DESTROY,
                                                        null
                                                    )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int fillBlocks(
        CommandSourceStack commandSourceStack,
        StructureBox structureBox,
        BlockInput blockInput,
        FillCommand.Mode mode,
        @Nullable Predicate<BlockPointer> predicate
    ) throws CommandSyntaxException {
        int i = structureBox.getSpanX() * structureBox.getSpanY() * structureBox.getSpanZ();
        if (i > 32768) {
            throw AREA_TOO_LARGE_EXCEPTION.create(32768, i);
        }

        List<BlockPos> list = Lists.newArrayList();
        ServerWorld serverWorld = commandSourceStack.getWorld();
        int j = 0;

        for (BlockPos blockPos : BlockPos.Mutable.iterateRegion(
            structureBox.minX, structureBox.minY, structureBox.minZ, structureBox.maxX, structureBox.maxY, structureBox.maxZ
        )) {
            if (predicate == null || predicate.test(new BlockPointer(serverWorld, blockPos, true))) {
                BlockInput blockInput2 = mode.filter.filter(structureBox, blockPos, blockInput, serverWorld);
                if (blockInput2 != null) {
                    BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
                    if (blockEntity != null && blockEntity instanceof Inventory) {
                        ((Inventory)blockEntity).clear();
                    }

                    if (blockInput2.set(serverWorld, blockPos, 2)) {
                        list.add(blockPos.immutable());
                        j++;
                    }
                }
            }
        }

        for (BlockPos blockPos2 : list) {
            Block block = serverWorld.getBlockState(blockPos2).getBlock();
            serverWorld.onBlockChanged(blockPos2, block);
        }

        if (j == 0) {
            throw NOTHING_HAPPENED_EXCEPTION.create();
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.fill.success", j), true);
        return j;
    }

    enum Mode {
        REPLACE((structureBox, blockPos, blockInput, serverWorld) -> blockInput),
        OUTLINE(
            (structureBox, blockPos, blockInput, serverWorld) -> blockPos.getX() != structureBox.minX
                    && blockPos.getX() != structureBox.maxX
                    && blockPos.getY() != structureBox.minY
                    && blockPos.getY() != structureBox.maxY
                    && blockPos.getZ() != structureBox.minZ
                    && blockPos.getZ() != structureBox.maxZ
                ? null
                : blockInput
        ),
        HOLLOW(
            (structureBox, blockPos, blockInput, serverWorld) -> blockPos.getX() != structureBox.minX
                    && blockPos.getX() != structureBox.maxX
                    && blockPos.getY() != structureBox.minY
                    && blockPos.getY() != structureBox.maxY
                    && blockPos.getZ() != structureBox.minZ
                    && blockPos.getZ() != structureBox.maxZ
                ? FillCommand.HOLLOW_CORE
                : blockInput
        ),
        DESTROY((structureBox, blockPos, blockInput, serverWorld) -> {
            serverWorld.breakBlock(blockPos, true);
            return blockInput;
        });

        public final SetBlockCommand.Filter filter;

        Mode(SetBlockCommand.Filter filter) {
            this.filter = filter;
        }
    }
}

