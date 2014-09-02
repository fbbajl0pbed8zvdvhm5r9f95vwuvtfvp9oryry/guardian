package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.biome.Biome;

public class class_50 extends class_56 {
    public LayeredBiomeSource field_92;
    public boolean field_93;
    public int field_94;
    public class_44 field_95;
    public List field_6245;
    public List field_6246 = Lists.newArrayList();
    public List field_6247 = Lists.newArrayList();

    public class_50() {
    }

    public class_50(LayeredBiomeSource var1, int var2, Random var3, int var4, int var5, List var6, int var7) {
        super(null, 0, var3, var4, var5);
        this.field_92 = var1;
        this.field_6245 = var6;
        this.field_94 = var7;
        Biome var8 = var1.getBiomeAt(new BlockPos(var4, 0, var5), Biome.DEFAULT);
        this.field_93 = var8 == Biome.DESERT || var8 == Biome.DESERT_HILLS;
        this.method_9281(this.field_93);
    }

    public LayeredBiomeSource method_105() {
        return this.field_92;
    }
}

