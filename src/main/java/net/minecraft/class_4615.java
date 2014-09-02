package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.ForestBiome;
import net.minecraft.world.biome.MutatedBiome;

class class_4615 extends MutatedBiome {
    class_4615(ForestBiome var1, int var2, Biome var3) {
        super(var2, var3);
        this.field_7238 = var1;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        this.original.decorate(var1, var2, var3);
    }
}

