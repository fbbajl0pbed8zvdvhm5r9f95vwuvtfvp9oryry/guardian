package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;

public class DarkOakTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature pickTree(Random random) {
        return null;
    }

    @Nullable
    @Override
    protected AbstractTreeFeature pickGiantTree(Random random) {
        return new DarkOakTreeFeature(true);
    }
}

