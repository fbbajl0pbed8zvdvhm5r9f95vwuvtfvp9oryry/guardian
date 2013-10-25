package net.minecraft.world.biome;

import net.minecraft.block.Blocks;

public class StoneBeachBiome extends Biome {
    public StoneBeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.field_7204 = Blocks.STONE;
        this.field_7206 = Blocks.STONE;
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 0;
        this.biomeDecorator.sugarcanePerChunk = 0;
        this.biomeDecorator.cactusPerChunk = 0;
    }
}

