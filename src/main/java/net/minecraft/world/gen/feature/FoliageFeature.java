package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public abstract class FoliageFeature extends Feature {
    public FoliageFeature(boolean var1) {
        super(var1);
    }

    protected boolean isBlockReplaceable(Block var1) {
        return var1.getMaterial() == Material.AIR
            || var1.getMaterial() == Material.FOLIAGE
            || var1 == Blocks.GRASS
            || var1 == Blocks.DIRT
            || var1 == Blocks.LOG
            || var1 == Blocks.LOG2
            || var1 == Blocks.SAPLING
            || var1 == Blocks.VINE;
    }

    public void method_6549(World var1, Random var2, int var3, int var4, int var5) {
    }
}

