package net.minecraft.world.gen.layer;

public class FlatWorldLayer {
    private int thickness = 1;
    private int field_4954 = 0;
    private int field_4955 = 0;
    private int field_4956 = 0;

    public FlatWorldLayer(int var1, int var2) {
        this.thickness = var1;
        this.field_4954 = var2;
    }

    public FlatWorldLayer(int var1, int var2, int var3) {
        this(var1, var2);
        this.field_4955 = var3;
    }

    public int getThickness() {
        return this.thickness;
    }

    public int method_4109() {
        return this.field_4954;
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
        String var1 = Integer.toString(this.field_4954);
        if (this.thickness > 1) {
            var1 = this.thickness + "x" + var1;
        }

        if (this.field_4955 > 0) {
            var1 = var1 + ":" + this.field_4955;
        }

        return var1;
    }
}

