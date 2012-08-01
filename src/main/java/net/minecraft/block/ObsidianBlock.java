package net.minecraft.block;

import java.util.Random;

public class ObsidianBlock extends StoneBlock {
    public ObsidianBlock(int var1, int var2) {
        super(var1, var2);
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.OBSIDIAN.id;
    }
}

