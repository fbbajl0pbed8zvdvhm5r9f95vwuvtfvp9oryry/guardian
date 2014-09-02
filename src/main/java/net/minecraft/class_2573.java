package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

public class class_2573 {
    private final short field_11603;
    private final BlockState field_11604;

    public class_2573(ChunkDeltaUpdateS2CPacket var1, short var2, BlockState var3) {
        this.field_11602 = var1;
        this.field_11603 = var2;
        this.field_11604 = var3;
    }

    public class_2573(ChunkDeltaUpdateS2CPacket var1, short var2, Chunk var3) {
        this.field_11602 = var1;
        this.field_11603 = var2;
        this.field_11604 = var3.method_9154(this.method_10649());
    }

    public BlockPos method_10649() {
        return new BlockPos(
            ChunkDeltaUpdateS2CPacket.method_10648(this.field_11602)
                .toBlockPos(this.field_11603 >> 12 & 15, this.field_11603 & 255, this.field_11603 >> 8 & 15)
        );
    }

    public short method_10650() {
        return this.field_11603;
    }

    public BlockState method_10651() {
        return this.field_11604;
    }
}

