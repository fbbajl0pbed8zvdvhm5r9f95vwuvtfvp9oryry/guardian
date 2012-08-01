package net.minecraft.world.biome;

public class StoneBeachBiome extends Biome {
    protected StoneBeachBiome(int var1) {
        super(var1);
        this.decorator.treeAttempts = -999;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 10;
    }
}

