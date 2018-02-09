package net.minecraft.world.gen.feature;

import net.minecraft.block.Block;
import net.minecraft.world.gen.Configuration;

public class BlockVeinConfiguration implements Configuration {
    public final Block block;
    public final int size;

    public BlockVeinConfiguration(Block block, int i) {
        this.block = block;
        this.size = i;
    }
}

