package net.minecraft.world.biome;

import net.minecraft.block.Blocks;

public class BeachBiome extends Biome {
    public BeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.field_7204 = Blocks.field_7431;
        this.field_7206 = Blocks.field_7431;
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 0;
        this.biomeDecorator.sugarcanePerChunk = 0;
        this.biomeDecorator.cactusPerChunk = 0;
    }
}

