package net.minecraft.server.world;

import net.minecraft.block.Block;

public class BlockEvent {
    private int x;
    private int y;
    private int z;
    private Block block;
    private int type;
    private int data;

    public BlockEvent(int var1, int var2, int var3, Block var4, int var5, int var6) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var5;
        this.data = var6;
        this.block = var4;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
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
        if (!(var1 instanceof BlockEvent)) {
            return false;
        }

        BlockEvent var2 = (BlockEvent)var1;
        return this.x == var2.x && this.y == var2.y && this.z == var2.z && this.type == var2.type && this.data == var2.data && this.block == var2.block;
    }

    @Override
    public String toString() {
        return "TE(" + this.x + "," + this.y + "," + this.z + ")," + this.type + "," + this.data + "," + this.block;
    }
}

