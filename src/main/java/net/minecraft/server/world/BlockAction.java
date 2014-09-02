package net.minecraft.server.world;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

public class BlockAction {
    private BlockPos pos;
    private Block block;
    private int type;
    private int data;

    public BlockAction(BlockPos var1, Block var2, int var3, int var4) {
        this.pos = var1;
        this.type = var3;
        this.data = var4;
        this.block = var2;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public int getType() {
        return this.type;
    }

    public int getData() {
        return this.data;
    }

    public Block getBlock() {
        return this.block;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof BlockAction)) {
            return false;
        }

        BlockAction var2 = (BlockAction)var1;
        return this.pos.equals(var2.pos) && this.type == var2.type && this.data == var2.data && this.block == var2.block;
    }

    @Override
    public String toString() {
        return "TE(" + this.pos + ")," + this.type + "," + this.data + "," + this.block;
    }
}

