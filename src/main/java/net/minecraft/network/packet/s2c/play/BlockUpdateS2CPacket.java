package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockUpdateS2CPacket implements Packet {
    private BlockPos pos;
    private BlockState state;

    public BlockUpdateS2CPacket() {
    }

    public BlockUpdateS2CPacket(World var1, BlockPos var2) {
        this.pos = var2;
        this.state = var1.getBlockState(var2);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.state = (BlockState)Block.BLOCK_STATES.fromId(var1.readVarInt());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
        var1.writeVarInt(Block.BLOCK_STATES.getId(this.state));
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockState getState() {
        return this.state;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

