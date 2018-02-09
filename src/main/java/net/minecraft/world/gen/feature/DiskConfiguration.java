package net.minecraft.world.gen.feature;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.world.gen.Configuration;

public class DiskConfiguration implements Configuration {
    public final Block block;
    public final int radius;
    public final int height;
    public final List<Block> targets;

    public DiskConfiguration(Block block, int i, int j, List<Block> list) {
        this.block = block;
        this.radius = i;
        this.height = j;
        this.targets = list;
    }
}

