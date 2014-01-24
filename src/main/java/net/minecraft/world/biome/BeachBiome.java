package net.minecraft.world.biome;

import net.minecraft.block.Blocks;

public class BeachBiome extends Biome {
    public BeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.SAND;
        this.subsurfaceBlock = Blocks.SAND;
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 0;
        this.decorator.sugarcaneAttempts = 0;
        this.decorator.cactusAttempts = 0;
    }
}

