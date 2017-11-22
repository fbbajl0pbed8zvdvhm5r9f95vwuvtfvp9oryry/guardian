package net.minecraft.server.world;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

public class BlockEvent {
    private final BlockPos pos;
    private final Block block;
    private final int type;
    private final int data;

    public BlockEvent(BlockPos blockPos, Block block, int i, int j) {
        this.pos = blockPos;
        this.block = block;
        this.type = i;
        this.data = j;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Block getBlock() {
        return this.block;
    }

    public int getData() {
        return this.type;
    }

    public int getType() {
        return this.data;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof BlockEvent)) {
            return false;
        }

        BlockEvent blockEvent = (BlockEvent)object;
        return this.pos.equals(blockEvent.pos) && this.type == blockEvent.type && this.data == blockEvent.data && this.block == blockEvent.block;
    }

    @Override
    public String toString() {
        return "TE(" + this.pos + ")," + this.type + "," + this.data + "," + this.block;
    }
}

