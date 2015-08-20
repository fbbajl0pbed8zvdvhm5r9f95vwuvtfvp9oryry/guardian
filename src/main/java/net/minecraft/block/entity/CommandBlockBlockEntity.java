package net.minecraft.block.entity;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity {
    private boolean powered;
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
            CommandBlockBlockEntity.this.getWorld().notifyBlockChanged(CommandBlockBlockEntity.this.pos);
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
    };

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.executor.writeNbt(nbtCompound);
        nbtCompound.putBoolean("powered", this.powered);
        nbtCompound.putBoolean("conditional", this.synced);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.powered = nbtCompound.getBoolean("powered");
        this.synced = nbtCompound.getBoolean("conditional");
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound nbtCompound = new NbtCompound();
        this.writeNbt(nbtCompound);
        return new BlockEntityUpdateS2CPacket(this.pos, 2, nbtCompound);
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

