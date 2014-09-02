package net.minecraft;

import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.ForestBiome;
import net.minecraft.world.biome.MutatedBiome;
import net.minecraft.world.gen.feature.FoliageFeature;

class class_4614 extends MutatedBiome {
    class_4614(ForestBiome var1, int var2, Biome var3) {
        super(var2, var3);
        this.field_7239 = var1;
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return var1.nextBoolean() ? ForestBiome.field_7234 : ForestBiome.field_7235;
    }
}

