package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.World;

class ForestBiome__7285129 extends MutatedBiome {
    ForestBiome__7285129(ForestBiome var1, int var2, Biome var3) {
        super(var2, var3);
        this.forestBiome = var1;
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        this.original.decorate(var1, var2, var3, var4);
    }
}

