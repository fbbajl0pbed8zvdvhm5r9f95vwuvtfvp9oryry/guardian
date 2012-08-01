package net.minecraft.world.biome;

import net.minecraft.block.Block;

public class BeachBiome extends Biome {
    public BeachBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.surfaceBlock = (byte)Block.SAND.id;
        this.subsurfaceBlock = (byte)Block.SAND.id;
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 0;
        this.decorator.sugarcaneAttempts = 0;
        this.decorator.cactusAttempts = 0;
    }
}

