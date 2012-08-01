package net.minecraft.world.biome;

import net.minecraft.block.Block;

public class BeachBiome extends Biome {
    public BeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.field_4617 = (byte)Block.SAND_BLOCK.id;
        this.field_4618 = (byte)Block.SAND_BLOCK.id;
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 0;
        this.biomeDecorator.sugarcanePerChunk = 0;
        this.biomeDecorator.cactusPerChunk = 0;
    }
}

