package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;

public class AcaciaTreeGenerator extends TreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature pickTree(Random random) {
        return new AcaciaTreeFeature(true);
    }
}

