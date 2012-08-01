package net.minecraft.world.biome;

public class class_1173 {
    public float[] field_4669;
    public float[] field_4670;
    public Biome[] field_4671;
    public int field_4672;
    public int field_4673;
    public long field_4674;

    public class_1173(BiomeCache var1, int var2, int var3) {
        this.field_4675 = var1;
        this.field_4669 = new float[256];
        this.field_4670 = new float[256];
        this.field_4671 = new Biome[256];
        this.field_4672 = var2;
        this.field_4673 = var3;
        BiomeCache.method_3842(var1).method_3860(this.field_4669, var2 << 4, var3 << 4, 16, 16);
        BiomeCache.method_3842(var1).method_3856(this.field_4670, var2 << 4, var3 << 4, 16, 16);
        BiomeCache.method_3842(var1).method_3858(this.field_4671, var2 << 4, var3 << 4, 16, 16, false);
    }

    public Biome method_3845(int var1, int var2) {
        return this.field_4671[var1 & 15 | (var2 & 15) << 4];
    }
}

