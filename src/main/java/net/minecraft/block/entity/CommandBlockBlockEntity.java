package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandResults;

public class CommandBlockBlockEntity extends BlockEntity {
    private final CommandExecutor executor = new CommandBlockBlockEntity__80984080(this);

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        this.executor.writeNbt(var1);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.executor.readNbt(var1);
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 2, var1);
    }

    public CommandExecutor getCommandExecutor() {
        return this.executor;
    }

    public CommandResults getCommandResults() {
        return this.executor.getResults();
    }
}

