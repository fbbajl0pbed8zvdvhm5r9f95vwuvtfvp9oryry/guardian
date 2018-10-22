package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.class_3915;
import net.minecraft.class_4213;
import net.minecraft.class_4229;
import net.minecraft.class_4252;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public class SetBlockCommand {
    private static final SimpleCommandExceptionType field_21783 = new SimpleCommandExceptionType(new TranslatableText("commands.setblock.failed"));

    public static void method_20994(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("setblock")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("pos", class_4252.method_19358())
                        .then(
                            CommandManager.method_17530("block", class_4229.method_19207())
                                .executes(
                                    commandContext -> method_20993(
                                        commandContext.getSource(),
                                        class_4252.method_19360(commandContext, "pos"),
                                        class_4229.method_19209(commandContext, "block"),
                                        SetBlockCommand.class_4428.REPLACE,
                                        null
                                    )
                                )
                                .then(
                                    CommandManager.method_17529("destroy")
                                        .executes(
                                            commandContext -> method_20993(
                                                commandContext.getSource(),
                                                class_4252.method_19360(commandContext, "pos"),
                                                class_4229.method_19209(commandContext, "block"),
                                                SetBlockCommand.class_4428.DESTROY,
                                                null
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("keep")
                                        .executes(
                                            commandContext -> method_20993(
                                                commandContext.getSource(),
                                                class_4252.method_19360(commandContext, "pos"),
                                                class_4229.method_19209(commandContext, "block"),
                                                SetBlockCommand.class_4428.REPLACE,
                                                cachedBlockPosition -> cachedBlockPosition.method_16937().method_8579(cachedBlockPosition.getPos())
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("replace")
                                        .executes(
                                            commandContext -> method_20993(
                                                commandContext.getSource(),
                                                class_4252.method_19360(commandContext, "pos"),
                                                class_4229.method_19209(commandContext, "block"),
                                                SetBlockCommand.class_4428.REPLACE,
                                                null
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int method_20993(
        class_3915 lvt0, BlockPos blockPos, class_4213 predicate, SetBlockCommand.class_4428 enum_, @Nullable Predicate<CachedBlockPosition> predicate2
    ) throws CommandSyntaxException {
        ServerWorld serverWorld = lvt0.method_17468();
        if (predicate2 != null && !predicate2.test(new CachedBlockPosition(serverWorld, blockPos, true))) {
            throw field_21783.create();
        }

        boolean bl;
        if (enum_ == SetBlockCommand.class_4428.DESTROY) {
            serverWorld.method_8535(blockPos, true);
            bl = !predicate.method_19037().isAir();
        } else {
            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                ((Inventory)blockEntity).clear();
            }

            bl = true;
        }

        if (bl && !predicate.method_19039(serverWorld, blockPos, 2)) {
            throw field_21783.create();
        }

        serverWorld.method_16342(blockPos, predicate.method_19037().getBlock());
        lvt0.method_17459(new TranslatableText("commands.setblock.success", blockPos.getX(), blockPos.getY(), blockPos.getZ()), true);
        return 1;
    }

    public interface class_4427 {
        @Nullable
        class_4213 filter(BlockBox blockBox, BlockPos blockPos, class_4213 predicate, ServerWorld serverWorld);
    }

    public enum class_4428 {
        REPLACE,
        OUTLINE,
        HOLLOW,
        DESTROY;
    }
}

