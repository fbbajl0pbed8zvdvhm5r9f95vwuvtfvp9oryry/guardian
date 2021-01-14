package net.minecraft.server.commands.data;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDataAccessor implements DataAccessor {
    private static final SimpleCommandExceptionType ERROR_NOT_A_BLOCK_ENTITY = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.data.block.invalid")
    );
    public static final Function<String, DataCommands.DataProvider> PROVIDER = string -> new DataCommands.DataProvider() {
        /**
         * Creates an accessor based on the command context. This should only refer to arguments registered in {@link createArgument}.
         */
        @Override
        public DataAccessor access(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
            BlockPos blockPos = BlockPosArgument.getLoadedBlockPos(context, string + "Pos");
            BlockEntity blockEntity = ((CommandSourceStack)context.getSource()).getLevel().getBlockEntity(blockPos);
            if (blockEntity == null) {
                throw BlockDataAccessor.ERROR_NOT_A_BLOCK_ENTITY.create();
            } else {
                return new BlockDataAccessor(blockEntity, blockPos);
            }
        }

        /**
         * Creates an argument used for accessing data related to this type of thing, including a literal to distinguish from other types.
         */
        @Override
        public ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> builder, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> action
        ) {
            return builder.then(
                Commands.literal("block")
                    .then((ArgumentBuilder<CommandSourceStack, ?>)action.apply(Commands.argument(string + "Pos", BlockPosArgument.blockPos())))
            );
        }
    };
    private final BlockEntity entity;
    private final BlockPos pos;

    public BlockDataAccessor(BlockEntity blockEntity, BlockPos blockPos) {
        this.entity = blockEntity;
        this.pos = blockPos;
    }

    @Override
    public void setData(CompoundTag other) {
        other.putInt("x", this.pos.getX());
        other.putInt("y", this.pos.getY());
        other.putInt("z", this.pos.getZ());
        BlockState blockState = this.entity.getLevel().getBlockState(this.pos);
        this.entity.load(blockState, other);
        this.entity.setChanged();
        this.entity.getLevel().sendBlockUpdated(this.pos, blockState, blockState, 3);
    }

    @Override
    public CompoundTag getData() {
        return this.entity.save(new CompoundTag());
    }

    @Override
    public Component getModifiedSuccess() {
        return new TranslatableComponent("commands.data.block.modified", this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    /**
     * Gets the message used as a result of querying the given NBT (both for /data get and /data get path)
     */
    @Override
    public Component getPrintSuccess(Tag nbt) {
        return new TranslatableComponent("commands.data.block.query", this.pos.getX(), this.pos.getY(), this.pos.getZ(), nbt.getPrettyDisplay());
    }

    /**
     * Gets the message used as a result of querying the given path with a scale.
     */
    @Override
    public Component getPrintSuccess(NbtPathArgument.NbtPath path, double scale, int value) {
        return new TranslatableComponent(
            "commands.data.block.get", path, this.pos.getX(), this.pos.getY(), this.pos.getZ(), String.format(Locale.ROOT, "%.2f", scale), value
        );
    }
}

