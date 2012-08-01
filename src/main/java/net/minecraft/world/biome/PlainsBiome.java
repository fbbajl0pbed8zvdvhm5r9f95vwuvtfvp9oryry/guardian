package net.minecraft.world.biome;

public class PlainsBiome extends Biome {
    protected PlainsBiome(int var1) {
        super(var1);
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.flowersPerChunk = 4;
        this.biomeDecorator.grassPerChunk = 10;
    }
}

