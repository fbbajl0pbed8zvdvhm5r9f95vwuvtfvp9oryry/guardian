package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;

public class JungleTreeFeature extends TreeFeature {
    public JungleTreeFeature(
        Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2
    ) {
        super(function, bl, i, blockState, blockState2, bl2);
    }

    @Override
    protected int getTreeHeight(Random random) {
        return this.baseHeight + random.nextInt(7);
    }
}

