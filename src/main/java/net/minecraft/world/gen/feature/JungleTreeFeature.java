package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.BlockState;

public class JungleTreeFeature extends TreeFeature {
    public JungleTreeFeature(boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2) {
        super(bl, i, blockState, blockState2, bl2);
    }

    @Override
    protected int getTreeHeight(Random random) {
        return this.baseHeight + random.nextInt(7);
    }
}

