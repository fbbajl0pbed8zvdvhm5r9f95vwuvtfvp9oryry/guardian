package net.minecraft.network.packet.s2c.play;

import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class BlocksUpdateS2CPacket__BlockUpdate {
    private final short position;
    private final BlockState state;

    public BlocksUpdateS2CPacket__BlockUpdate(BlocksUpdateS2CPacket var1, short var2, BlockState var3) {
        this.f_54936652 = var1;
        this.position = var2;
        this.state = var3;
    }

    public BlocksUpdateS2CPacket__BlockUpdate(BlocksUpdateS2CPacket var1, short var2, WorldChunk var3) {
        this.f_54936652 = var1;
        this.position = var2;
        this.state = var3.getBlockState(this.getBlockPos());
    }

    public BlockPos getBlockPos() {
        return new BlockPos(
            BlocksUpdateS2CPacket.m_11484656(this.f_54936652).getBlockPos(this.position >> 12 & 15, this.position & 255, this.position >> 8 & 15)
        );
    }

    public short getPosition() {
        return this.position;
    }

    public BlockState getBlockState() {
        return this.state;
    }
}

