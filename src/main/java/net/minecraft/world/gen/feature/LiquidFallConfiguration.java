package net.minecraft.world.gen.feature;

import net.minecraft.block.Block;
import net.minecraft.world.gen.Configuration;

public class LiquidFallConfiguration implements Configuration {
    public final Block liquid;

    public LiquidFallConfiguration(Block block) {
        this.liquid = block;
    }
}

