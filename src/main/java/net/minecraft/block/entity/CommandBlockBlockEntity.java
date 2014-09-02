package net.minecraft.block.entity;

import net.minecraft.class_4671;
import net.minecraft.command.CommandStats;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.world.CommandBlockExecutor;

public class CommandBlockBlockEntity extends BlockEntity {
    private final CommandBlockExecutor executor = new class_4671(this);

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        this.executor.toNbt(var1);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.executor.fromNbt(var1);
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 2, var1);
    }

    public CommandBlockExecutor getCommandExecutor() {
        return this.executor;
    }

    public CommandStats getCommandStats() {
        return this.executor.getCommandStats();
    }
}

