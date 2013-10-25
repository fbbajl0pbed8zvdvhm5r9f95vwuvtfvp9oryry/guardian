package net.minecraft.server.world;

import net.minecraft.block.Block;

public class BlockAction {
    private int field_4607;
    private int field_4608;
    private int field_4609;
    private Block block;
    private int type;
    private int data;

    public BlockAction(int var1, int var2, int var3, Block var4, int var5, int var6) {
        this.field_4607 = var1;
        this.field_4608 = var2;
        this.field_4609 = var3;
        this.type = var5;
        this.data = var6;
        this.block = var4;
    }

    public int method_3810() {
        return this.field_4607;
    }

    public int method_3811() {
        return this.field_4608;
    }

    public int method_3812() {
        return this.field_4609;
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
        return this.field_4607 == var2.field_4607
            && this.field_4608 == var2.field_4608
            && this.field_4609 == var2.field_4609
            && this.type == var2.type
            && this.data == var2.data
            && this.block == var2.block;
    }

    @Override
    public String toString() {
        return "TE(" + this.field_4607 + "," + this.field_4608 + "," + this.field_4609 + ")," + this.type + "," + this.data + "," + this.block;
    }
}

