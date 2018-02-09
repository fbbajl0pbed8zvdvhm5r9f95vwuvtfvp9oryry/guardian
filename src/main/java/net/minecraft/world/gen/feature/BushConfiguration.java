package net.minecraft.world.gen.feature;

import net.minecraft.block.Block;
import net.minecraft.world.gen.Configuration;

public class BushConfiguration implements Configuration {
    public final Block bush;

    public BushConfiguration(Block block) {
        this.bush = block;
    }
}

