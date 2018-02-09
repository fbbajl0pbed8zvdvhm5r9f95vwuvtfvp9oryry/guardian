package net.minecraft.world.gen.feature;

import net.minecraft.block.Block;
import net.minecraft.world.gen.Configuration;

public class LakeConfiguration implements Configuration {
    public final Block liquid;

    public LakeConfiguration(Block block) {
        this.liquid = block;
    }
}

