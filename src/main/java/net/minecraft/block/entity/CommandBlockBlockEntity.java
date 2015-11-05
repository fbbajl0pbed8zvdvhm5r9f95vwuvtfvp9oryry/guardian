package net.minecraft.block.entity;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity {
    private boolean powered;
    private boolean auto;
    private boolean conditionMet;
    private boolean synced;
    private final CommandExecutor executor = new CommandExecutor() {
        @Override
        public BlockPos getCommandSourceBlockPos() {
            return CommandBlockBlockEntity.this.pos;
        }

        @Override
        public Vec3d getCommandSourcePos() {
            return new Vec3d(
                CommandBlockBlockEntity.this.pos.getX() + 0.5, CommandBlockBlockEntity.this.pos.getY() + 0.5, CommandBlockBlockEntity.this.pos.getZ() + 0.5
            );
        }

        @Override
        public World getCommandSourceWorld() {
            return CommandBlockBlockEntity.this.getWorld();
        }

        @Override
        public void setCommand(String string) {
            super.setCommand(string);
            CommandBlockBlockEntity.this.markDirty();
        }

        @Override
        public void markDirty() {
            BlockState blockState = CommandBlockBlockEntity.this.world.getBlockState(CommandBlockBlockEntity.this.pos);
            CommandBlockBlockEntity.this.getWorld().notifyBlockChanged(CommandBlockBlockEntity.this.pos, blockState, blockState, 3);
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
        public Entity asEntity() {
            return null;
        }

        @Override
        public MinecraftServer getServer() {
            return CommandBlockBlockEntity.this.world.getServer();
        }
    };

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.executor.writeNbt(nbtCompound);
        nbtCompound.putBoolean("powered", this.isPowered());
        nbtCompound.putBoolean("conditionMet", this.wasConditionMet());
        nbtCompound.putBoolean("auto", this.isAuto());
    }

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.setPowered(nbtCompound.getBoolean("powered"));
        this.markConditionMet(nbtCompound.getBoolean("conditionMet"));
        this.setAuto(nbtCompound.getBoolean("auto"));
    }

    @Override
    public Packet<?> createUpdatePacket() {
        if (this.isSynced()) {
            this.setSynced(false);
            NbtCompound nbtCompound = new NbtCompound();
            this.writeNbt(nbtCompound);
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

    public CommandResults getCommandResults() {
        return this.executor.getResults();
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
            Block block = this.getBlock();
            if (block instanceof CommandBlock) {
                BlockPos blockPos = this.getPos();
                CommandBlock commandBlock = (CommandBlock)block;
                this.conditionMet = !this.isConditional() || commandBlock.isConditionMet(this.world, blockPos, this.world.getBlockState(blockPos));
                this.world.scheduleTick(blockPos, block, block.getTickRate(this.world));
                if (this.conditionMet) {
                    commandBlock.runChain(this.world, blockPos);
                }
            }
        }
    }

    public boolean wasConditionMet() {
        return this.conditionMet;
    }

    public void markConditionMet(boolean bl) {
        this.conditionMet = bl;
    }

    public boolean isSynced() {
        return this.synced;
    }

    public void setSynced(boolean bl) {
        this.synced = bl;
    }

    public CommandBlockBlockEntity.Mode getMode() {
        Block block = this.getBlock();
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
        this.block = null;
        super.cancelRemoval();
    }

    public enum Mode {
        SEQUENCE,
        AUTO,
        REDSTONE;
    }
}

