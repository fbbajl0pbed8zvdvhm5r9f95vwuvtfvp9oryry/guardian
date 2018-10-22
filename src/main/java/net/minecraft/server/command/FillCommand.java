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
import net.minecraft.class_3915;
import net.minecraft.class_4213;
import net.minecraft.class_4220;
import net.minecraft.class_4229;
import net.minecraft.class_4252;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public class FillCommand {
    private static final Dynamic2CommandExceptionType field_21745 = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.fill.toobig", object, object2)
    );
    private static final class_4213 field_21746 = new class_4213(Blocks.AIR.getDefaultState(), Collections.emptySet(), null);
    private static final SimpleCommandExceptionType field_21747 = new SimpleCommandExceptionType(new TranslatableText("commands.fill.failed"));

    public static void method_20778(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("fill")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("from", class_4252.method_19358())
                        .then(
                            CommandManager.method_17530("to", class_4252.method_19358())
                                .then(
                                    CommandManager.method_17530("block", class_4229.method_19207())
                                        .executes(
                                            commandContext -> method_20777(
                                                commandContext.getSource(),
                                                new BlockBox(class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")),
                                                class_4229.method_19209(commandContext, "block"),
                                                FillCommand.class_4423.REPLACE,
                                                null
                                            )
                                        )
                                        .then(
                                            CommandManager.method_17529("replace")
                                                .executes(
                                                    commandContext -> method_20777(
                                                        commandContext.getSource(),
                                                        new BlockBox(
                                                            class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")
                                                        ),
                                                        class_4229.method_19209(commandContext, "block"),
                                                        FillCommand.class_4423.REPLACE,
                                                        null
                                                    )
                                                )
                                                .then(
                                                    CommandManager.method_17530("filter", class_4220.method_19107())
                                                        .executes(
                                                            commandContext -> method_20777(
                                                                commandContext.getSource(),
                                                                new BlockBox(
                                                                    class_4252.method_19360(commandContext, "from"),
                                                                    class_4252.method_19360(commandContext, "to")
                                                                ),
                                                                class_4229.method_19209(commandContext, "block"),
                                                                FillCommand.class_4423.REPLACE,
                                                                class_4220.method_19109(commandContext, "filter")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("keep")
                                                .executes(
                                                    commandContext -> method_20777(
                                                        commandContext.getSource(),
                                                        new BlockBox(
                                                            class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")
                                                        ),
                                                        class_4229.method_19209(commandContext, "block"),
                                                        FillCommand.class_4423.REPLACE,
                                                        cachedBlockPosition -> cachedBlockPosition.method_16937().method_8579(cachedBlockPosition.getPos())
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("outline")
                                                .executes(
                                                    commandContext -> method_20777(
                                                        commandContext.getSource(),
                                                        new BlockBox(
                                                            class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")
                                                        ),
                                                        class_4229.method_19209(commandContext, "block"),
                                                        FillCommand.class_4423.OUTLINE,
                                                        null
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("hollow")
                                                .executes(
                                                    commandContext -> method_20777(
                                                        commandContext.getSource(),
                                                        new BlockBox(
                                                            class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")
                                                        ),
                                                        class_4229.method_19209(commandContext, "block"),
                                                        FillCommand.class_4423.HOLLOW,
                                                        null
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("destroy")
                                                .executes(
                                                    commandContext -> method_20777(
                                                        commandContext.getSource(),
                                                        new BlockBox(
                                                            class_4252.method_19360(commandContext, "from"), class_4252.method_19360(commandContext, "to")
                                                        ),
                                                        class_4229.method_19209(commandContext, "block"),
                                                        FillCommand.class_4423.DESTROY,
                                                        null
                                                    )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int method_20777(
        class_3915 lvt0, BlockBox blockBox, class_4213 predicate, FillCommand.class_4423 enum_, @Nullable Predicate<CachedBlockPosition> predicate2
    ) throws CommandSyntaxException {
        int i = blockBox.getBlockCountX() * blockBox.getBlockCountY() * blockBox.getBlockCountZ();
        if (i > 32768) {
            throw field_21745.create(32768, i);
        }

        List<BlockPos> list = Lists.newArrayList();
        ServerWorld serverWorld = lvt0.method_17468();
        int j = 0;

        for (BlockPos blockPos : BlockPos.Mutable.iterate(blockBox.minX, blockBox.minY, blockBox.minZ, blockBox.maxX, blockBox.maxY, blockBox.maxZ)) {
            if (predicate2 == null || predicate2.test(new CachedBlockPosition(serverWorld, blockPos, true))) {
                class_4213 predicate3 = enum_.field_21752.filter(blockBox, blockPos, predicate, serverWorld);
                if (predicate3 != null) {
                    BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
                    if (blockEntity != null && blockEntity instanceof Inventory) {
                        ((Inventory)blockEntity).clear();
                    }

                    if (predicate3.method_19039(serverWorld, blockPos, 2)) {
                        list.add(blockPos.toImmutable());
                        j++;
                    }
                }
            }
        }

        for (BlockPos blockPos2 : list) {
            Block block = serverWorld.getBlockState(blockPos2).getBlock();
            serverWorld.method_16342(blockPos2, block);
        }

        if (j == 0) {
            throw field_21747.create();
        }

        lvt0.method_17459(new TranslatableText("commands.fill.success", j), true);
        return j;
    }

    enum class_4423 {
        REPLACE((blockBox, blockPos, predicate, serverWorld) -> predicate),
        OUTLINE(
            (blockBox, blockPos, predicate, serverWorld) -> blockPos.getX() != blockBox.minX
                    && blockPos.getX() != blockBox.maxX
                    && blockPos.getY() != blockBox.minY
                    && blockPos.getY() != blockBox.maxY
                    && blockPos.getZ() != blockBox.minZ
                    && blockPos.getZ() != blockBox.maxZ
                ? null
                : predicate
        ),
        HOLLOW(
            (blockBox, blockPos, predicate, serverWorld) -> blockPos.getX() != blockBox.minX
                    && blockPos.getX() != blockBox.maxX
                    && blockPos.getY() != blockBox.minY
                    && blockPos.getY() != blockBox.maxY
                    && blockPos.getZ() != blockBox.minZ
                    && blockPos.getZ() != blockBox.maxZ
                ? FillCommand.field_21746
                : predicate
        ),
        DESTROY((blockBox, blockPos, predicate, serverWorld) -> {
            serverWorld.method_8535(blockPos, true);
            return predicate;
        });

        public final SetBlockCommand.class_4427 field_21752;

        class_4423(SetBlockCommand.class_4427 lvt3) {
            this.field_21752 = lvt3;
        }
    }
}

