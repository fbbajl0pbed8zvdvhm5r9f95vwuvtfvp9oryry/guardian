package net.minecraft.block.entity;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class CommandBlockBlockEntity extends BlockEntity {
    private boolean powered;
    private boolean auto;
    private boolean conditionMet;
    private boolean synced;
    private final CommandExecutor executor = new CommandExecutor() {
        @Override
        public void setCommand(String string) {
            super.setCommand(string);
            CommandBlockBlockEntity.this.markDirty();
        }

        @Override
        public ServerWorld getWorld() {
            return (ServerWorld)CommandBlockBlockEntity.this.world;
        }

        @Override
        public void markDirty() {
            BlockState blockState = CommandBlockBlockEntity.this.world.getBlockState(CommandBlockBlockEntity.this.pos);
            this.getWorld().notifyBlockChanged(CommandBlockBlockEntity.this.pos, blockState, blockState, 3);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public int getType() {
            return 0;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void writeInfo(ByteBuf byteBuf) {
            byteBuf.writeInt(CommandBlockBlockEntity.this.pos.getX());
            byteBuf.writeInt(CommandBlockBlockEntity.this.pos.getY());
            byteBuf.writeInt(CommandBlockBlockEntity.this.pos.getZ());
        }

        @Override
        public CommandSourceStack createCommandSourceStack() {
            return new CommandSourceStack(
                this,
                new Vec3d(
                    CommandBlockBlockEntity.this.pos.getX() + 0.5, CommandBlockBlockEntity.this.pos.getY() + 0.5, CommandBlockBlockEntity.this.pos.getZ() + 0.5
                ),
                Vec2f.ZERO,
                this.getWorld(),
                2,
                this.getName(),
                new LiteralText(this.getName()),
                this.getWorld().getServer(),
                null
            );
        }
    };

    public CommandBlockBlockEntity() {
        super(BlockEntityType.COMMAND_BLOCK);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.executor.writeNbt(nbtCompound);
        nbtCompound.putBoolean("powered", this.isPowered());
        nbtCompound.putBoolean("conditionMet", this.wasConditionMet());
        nbtCompound.putBoolean("auto", this.isAuto());
        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.powered = nbtCompound.getBoolean("powered");
        this.conditionMet = nbtCompound.getBoolean("conditionMet");
        this.setAuto(nbtCompound.getBoolean("auto"));
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        if (this.isSynced()) {
            this.setSynced(false);
            NbtCompound nbtCompound = this.writeNbt(new NbtCompound());
            return new BlockEntityUpdateS2CPacket(this.pos, 2, nbtCompound);
        } else {
            return null;
        }
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }

    public CommandExecutor getCommandExecutor() {
        return this.executor;
    }

    public void setPowered(boolean bl) {
        this.powered = bl;
    }

    public boolean isPowered() {
        return this.powered;
    }

    public boolean isAuto() {
        return this.auto;
    }

    public void setAuto(boolean bl) {
        boolean bl2 = this.auto;
        this.auto = bl;
        if (!bl2 && bl && !this.powered && this.world != null && this.getMode() != CommandBlockBlockEntity.Mode.SEQUENCE) {
            Block block = this.getBlockState().getBlock();
            if (block instanceof CommandBlock) {
                this.markConditionMet();
                this.world.getBlockTicks().scheduleTick(this.pos, block, block.getTickRate(this.world));
            }
        }
    }

    public boolean wasConditionMet() {
        return this.conditionMet;
    }

    public boolean markConditionMet() {
        this.conditionMet = true;
        if (this.isConditional()) {
            BlockPos blockPos = this.pos.offset(this.world.getBlockState(this.pos).get(CommandBlock.FACING).getOpposite());
            if (this.world.getBlockState(blockPos).getBlock() instanceof CommandBlock) {
                BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
                this.conditionMet = blockEntity instanceof CommandBlockBlockEntity
                    && ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().getSuccessCount() > 0;
            } else {
                this.conditionMet = false;
            }
        }

        return this.conditionMet;
    }

    public boolean isSynced() {
        return this.synced;
    }

    public void setSynced(boolean bl) {
        this.synced = bl;
    }

    public CommandBlockBlockEntity.Mode getMode() {
        Block block = this.getBlockState().getBlock();
        if (block == Blocks.COMMAND_BLOCK) {
            return CommandBlockBlockEntity.Mode.REDSTONE;
        } else if (block == Blocks.REPEATING_COMMAND_BLOCK) {
            return CommandBlockBlockEntity.Mode.AUTO;
        } else {
            return block == Blocks.CHAIN_COMMAND_BLOCK ? CommandBlockBlockEntity.Mode.SEQUENCE : CommandBlockBlockEntity.Mode.REDSTONE;
        }
    }

    public boolean isConditional() {
        BlockState blockState = this.world.getBlockState(this.getPos());
        return blockState.getBlock() instanceof CommandBlock ? blockState.get(CommandBlock.CONDITIONAL) : false;
    }

    @Override
    public void cancelRemoval() {
        this.clearBlockCache();
        super.cancelRemoval();
    }

    public enum Mode {
        SEQUENCE,
        AUTO,
        REDSTONE;
    }
}

