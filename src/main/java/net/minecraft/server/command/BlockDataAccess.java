package net.minecraft.server.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BlockDataAccess implements DataAccess {
    private static final SimpleCommandExceptionType INVALID_BLOCK_DATA_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.data.block.invalid")
    );
    public static final Function<String, DataCommand.DataSource> SOURCE = string -> new DataCommand.DataSource() {
        @Override
        public DataAccess get(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
            BlockPos blockPos = BlockPosArgument.getLoadedBlockPos(commandContext, string + "Pos");
            BlockEntity blockEntity = ((CommandSourceStack)commandContext.getSource()).getWorld().getBlockEntity(blockPos);
            if (blockEntity == null) {
                throw BlockDataAccess.INVALID_BLOCK_DATA_EXCEPTION.create();
            } else {
                return new BlockDataAccess(blockEntity, blockPos);
            }
        }

        @Override
        public ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
            Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function
        ) {
            return argumentBuilder.then(
                CommandManager.literal("block")
                    .then((ArgumentBuilder<CommandSourceStack, ?>)function.apply(CommandManager.argument(string + "Pos", BlockPosArgument.blockPos())))
            );
        }
    };
    private final BlockEntity blockEntity;
    private final BlockPos pos;

    public BlockDataAccess(BlockEntity blockEntity, BlockPos blockPos) {
        this.blockEntity = blockEntity;
        this.pos = blockPos;
    }

    @Override
    public void setData(NbtCompound nbtCompound) {
        nbtCompound.putInt("x", this.pos.getX());
        nbtCompound.putInt("y", this.pos.getY());
        nbtCompound.putInt("z", this.pos.getZ());
        this.blockEntity.readNbt(nbtCompound);
        this.blockEntity.markDirty();
        BlockState blockState = this.blockEntity.getWorld().getBlockState(this.pos);
        this.blockEntity.getWorld().notifyBlockChanged(this.pos, blockState, blockState, 3);
    }

    @Override
    public NbtCompound getData() {
        return this.blockEntity.writeNbt(new NbtCompound());
    }

    @Override
    public Text getSuccessForModified() {
        return new TranslatableText("commands.data.block.modified", this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    @Override
    public Text getSuccessForPrint(NbtElement nbtElement) {
        return new TranslatableText("commands.data.block.query", this.pos.getX(), this.pos.getY(), this.pos.getZ(), nbtElement.getDisplayText());
    }

    @Override
    public Text getSuccessForPrint(NbtPathArgument.NbtPath nbtPath, double d, int i) {
        return new TranslatableText(
            "commands.data.block.get", nbtPath, this.pos.getX(), this.pos.getY(), this.pos.getZ(), String.format(Locale.ROOT, "%.2f", d), i
        );
    }
}

