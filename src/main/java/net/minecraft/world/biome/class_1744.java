package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.gen.feature.FoliageFeature;

class class_1744 extends MutatedBiome {
    class_1744(ForestBiome var1, int var2, Biome var3) {
        super(var2, var3);
        this.field_7238 = var1;
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return var1.nextBoolean() ? ForestBiome.field_7234 : ForestBiome.field_7235;
    }
}

