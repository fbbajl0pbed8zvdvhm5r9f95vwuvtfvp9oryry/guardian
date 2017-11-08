package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BlockDataCommand {
    private static final SimpleCommandExceptionType f_79072629 = new SimpleCommandExceptionType(
        "commands.blockdata.invalid", "The target block is not a block entity"
    );
    private static final SimpleCommandExceptionType f_63774971 = new SimpleCommandExceptionType("commands.blockdata.failed", "Nothing changed!");

    public static void m_27959665(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("blockdata")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("pos", BlockPosArgument.blockPos())
                        .executes(commandContext -> m_15991928(commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "pos")))
                        .then(
                            CommandManager.argument("nbt", NbtCompoundArgument.nbtCompound())
                                .executes(
                                    commandContext -> m_18761677(
                                        commandContext.getSource(),
                                        BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                        NbtCompoundArgument.getNbtCompound(commandContext, "nbt")
                                    )
                                )
                        )
                )
        );
    }

    private static int m_18761677(CommandSourceStack commandSourceStack, BlockPos blockPos, NbtCompound nbtCompound) throws CommandSyntaxException {
        ServerWorld serverWorld = commandSourceStack.getWorld();
        BlockState blockState = serverWorld.getBlockState(blockPos);
        BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
        if (blockEntity == null) {
            throw f_79072629.create();
        }

        NbtCompound nbtCompound2 = blockEntity.writeNbt(new NbtCompound());
        NbtCompound nbtCompound3 = nbtCompound2.copy();
        nbtCompound2.merge(nbtCompound);
        nbtCompound2.putInt("x", blockPos.getX());
        nbtCompound2.putInt("y", blockPos.getY());
        nbtCompound2.putInt("z", blockPos.getZ());
        if (nbtCompound2.equals(nbtCompound3)) {
            throw f_63774971.create();
        }

        blockEntity.readNbt(nbtCompound2);
        blockEntity.markDirty();
        serverWorld.notifyBlockChanged(blockPos, blockState, blockState, 3);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.blockdata.success", blockPos.getX(), blockPos.getY(), blockPos.getZ(), nbtCompound2.getDisplayText()), true
        );
        return 1;
    }

    private static int m_15991928(CommandSourceStack commandSourceStack, BlockPos blockPos) throws CommandSyntaxException {
        ServerWorld serverWorld = commandSourceStack.getWorld();
        BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
        if (blockEntity == null) {
            throw f_79072629.create();
        }

        NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.blockdata.query", blockPos.getX(), blockPos.getY(), blockPos.getZ(), nbtCompound.getDisplayText()), false
        );
        return 1;
    }
}

