package net.minecraft.world.gen.layer;

import net.minecraft.block.Block;

public class FlatWorldLayer {
    private Block field_7538;
    private int thickness = 1;
    private int field_4955;
    private int field_4956;

    public FlatWorldLayer(int var1, Block var2) {
        this.thickness = var1;
        this.field_7538 = var2;
    }

    public FlatWorldLayer(int var1, Block var2, int var3) {
        this(var1, var2);
        this.field_4955 = var3;
    }

    public int getThickness() {
        return this.thickness;
    }

    public Block getBlock() {
        return this.field_7538;
    }

    public int getBlockData() {
        return this.field_4955;
    }

    public int method_4111() {
        return this.field_4956;
    }

    public void setLayerLevel(int var1) {
        this.field_4956 = var1;
    }

    @Override
    public String toString() {
        String var1 = Integer.toString(Block.getIdByBlock(this.field_7538));
        if (this.thickness > 1) {
            var1 = this.thickness + "x" + var1;
        }

        if (this.field_4955 > 0) {
            var1 = var1 + ":" + this.field_4955;
        }

        return var1;
    }
}

