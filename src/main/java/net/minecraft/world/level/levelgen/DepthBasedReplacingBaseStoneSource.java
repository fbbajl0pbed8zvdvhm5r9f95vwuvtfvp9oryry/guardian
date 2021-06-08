package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class DepthBasedReplacingBaseStoneSource implements BaseStoneSource {
    private static final int ALWAYS_REPLACE_BELOW_Y = -8;
    private static final int NEVER_REPLACE_ABOVE_Y = 0;
    private final WorldgenRandom random;
    private final long seed;
    private final BlockState normalBlock;
    private final BlockState replacementBlock;
    private final NoiseGeneratorSettings settings;

    public DepthBasedReplacingBaseStoneSource(long seed, BlockState normalBlock, BlockState replacementBlock, NoiseGeneratorSettings settings) {
        this.random = new WorldgenRandom(seed);
        this.seed = seed;
        this.normalBlock = normalBlock;
        this.replacementBlock = replacementBlock;
        this.settings = settings;
    }

    @Override
    public BlockState getBaseBlock(int x, int y, int z) {
        if (!this.settings.isDeepslateEnabled()) {
            return this.normalBlock;
        }

        if (y < -8) {
            return this.replacementBlock;
        }

        if (y > 0) {
            return this.normalBlock;
        }

        double d = Mth.map(y, -8.0, 0.0, 1.0, 0.0);
        this.random.setBaseStoneSeed(this.seed, x, y, z);
        return this.random.nextFloat() < d ? this.replacementBlock : this.normalBlock;
    }
}

