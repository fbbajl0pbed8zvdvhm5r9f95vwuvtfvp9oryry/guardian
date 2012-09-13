package net.minecraft.world.gen.chunk;

public class FlatWorldLayer {
    private int size = 1;
    private int block = 0;
    private int metadata = 0;
    private int y = 0;

    public FlatWorldLayer(int var1, int var2) {
        this.size = var1;
        this.block = var2;
    }

    public FlatWorldLayer(int var1, int var2, int var3) {
        this(var1, var2);
        this.metadata = var3;
    }

    public int getSize() {
        return this.size;
    }

    public int getBlock() {
        return this.block;
    }

    public int getBlockMetadata() {
        return this.metadata;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int var1) {
        this.y = var1;
    }

    @Override
    public String toString() {
        String var1 = Integer.toString(this.block);
        if (this.size > 1) {
            var1 = this.size + "x" + var1;
        }

        if (this.metadata > 0) {
            var1 = var1 + ":" + this.metadata;
        }

        return var1;
    }
}

