package net.minecraft.world.biome;

import net.minecraft.block.Blocks;

public class StoneBeachBiome extends Biome {
    public StoneBeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.STONE;
        this.subsurfaceBlock = Blocks.STONE;
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 0;
        this.decorator.sugarcaneAttempts = 0;
        this.decorator.cactusAttempts = 0;
    }
}

