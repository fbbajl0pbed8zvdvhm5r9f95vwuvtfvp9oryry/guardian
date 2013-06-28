package net.minecraft.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.biome.Biome;

public class class_50 extends class_56 {
    public final LayeredBiomeSource field_92;
    public final boolean field_93;
    public final int field_94;
    public class_44 field_95;
    public List field_6245;
    public List field_6246 = new ArrayList();
    public List field_6247 = new ArrayList();

    public class_50(LayeredBiomeSource var1, int var2, Random var3, int var4, int var5, List var6, int var7) {
        super(null, 0, var3, var4, var5);
        this.field_92 = var1;
        this.field_6245 = var6;
        this.field_94 = var7;
        Biome var8 = var1.method_3853(var4, var5);
        this.field_93 = var8 == Biome.DESERT || var8 == Biome.DESERT_HILLS;
        this.field_6248 = this;
    }

    public LayeredBiomeSource method_105() {
        return this.field_92;
    }
}

