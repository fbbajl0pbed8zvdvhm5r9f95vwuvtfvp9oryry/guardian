package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.command.argument.BlockArgument;
import net.minecraft.command.argument.BlockInput;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class SetBlockCommand {
    private static final SimpleCommandExceptionType NOTHING_HAPPENED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.setblock.failed", "Could not set the block"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("setblock")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("pos", BlockPosArgument.blockPos())
                        .then(
                            CommandManager.argument("block", BlockArgument.block())
                                .executes(
                                    commandContext -> setBlock(
                                        commandContext.getSource(),
                                        BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                        BlockArgument.getBlock(commandContext, "block"),
                                        SetBlockCommand.Mode.REPLACE,
                                        null
                                    )
                                )
                                .then(
                                    CommandManager.literal("destroy")
                                        .executes(
                                            commandContext -> setBlock(
                                                commandContext.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                BlockArgument.getBlock(commandContext, "block"),
                                                SetBlockCommand.Mode.DESTROY,
                                                null
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("keep")
                                        .executes(
                                            commandContext -> setBlock(
                                                commandContext.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                BlockArgument.getBlock(commandContext, "block"),
                                                SetBlockCommand.Mode.REPLACE,
                                                blockPointer -> blockPointer.getWorld().isAir(blockPointer.getPos())
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("replace")
                                        .executes(
                                            commandContext -> setBlock(
                                                commandContext.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                BlockArgument.getBlock(commandContext, "block"),
                                                SetBlockCommand.Mode.REPLACE,
                                                null
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int setBlock(
        CommandSourceStack commandSourceStack, BlockPos blockPos, BlockInput blockInput, SetBlockCommand.Mode mode, @Nullable Predicate<BlockPointer> predicate
    ) throws CommandSyntaxException {
        ServerWorld serverWorld = commandSourceStack.getWorld();
        if (predicate != null && !predicate.test(new BlockPointer(serverWorld, blockPos, true))) {
            throw NOTHING_HAPPENED_EXCEPTION.create();
        }

        boolean bl;
        if (mode == SetBlockCommand.Mode.DESTROY) {
            serverWorld.breakBlock(blockPos, true);
            bl = !blockInput.getState().isAir();
        } else {
            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                ((Inventory)blockEntity).clear();
            }

            bl = true;
        }

        if (bl && !blockInput.set(serverWorld, blockPos, 2)) {
            throw NOTHING_HAPPENED_EXCEPTION.create();
        }

        serverWorld.onBlockChanged(blockPos, blockInput.getState().getBlock());
        commandSourceStack.sendSuccess(new TranslatableText("commands.setblock.success", blockPos.getX(), blockPos.getY(), blockPos.getZ()), true);
        return 1;
    }

    public interface Filter {
        @Nullable
        BlockInput filter(StructureBox structureBox, BlockPos blockPos, BlockInput blockInput, ServerWorld serverWorld);
    }

    public enum Mode {
        REPLACE,
        OUTLINE,
        HOLLOW,
        DESTROY;
    }
}

