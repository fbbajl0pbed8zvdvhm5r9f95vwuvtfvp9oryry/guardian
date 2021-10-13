package net.minecraft.world.gen;

import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.RandomDeriver;
import org.apache.commons.lang3.Validate;

public class LayerTransitionBlockSource implements BlockSource {
    private final RandomDeriver randomDeriver;
    @Nullable
    private final BlockState belowState;
    @Nullable
    private final BlockState aboveState;
    private final int minY;
    private final int maxY;

    public LayerTransitionBlockSource(RandomDeriver randomDeriver, @Nullable BlockState belowState, @Nullable BlockState aboveState, int minY, int maxY) {
        this.randomDeriver = randomDeriver;
        this.belowState = belowState;
        this.aboveState = aboveState;
        this.minY = minY;
        this.maxY = maxY;
        Validate.isTrue(minY < maxY, "Below bounds (" + minY + ") need to be smaller than above bounds (" + maxY + ")");
    }

    @Nullable
    @Override
    public BlockState apply(ChunkNoiseSampler sampler, int x, int y, int z) {
        if (y <= this.minY) {
            return this.belowState;
        }

        if (y >= this.maxY) {
            return this.aboveState;
        }

        double d = MathHelper.lerpFromProgress(y, this.minY, this.maxY, 1.0, 0.0);
        AbstractRandom abstractRandom = this.randomDeriver.createRandom(x, y, z);
        return abstractRandom.nextFloat() < d ? this.belowState : this.aboveState;
    }
}

