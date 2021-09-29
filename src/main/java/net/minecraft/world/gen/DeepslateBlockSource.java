package net.minecraft.world.gen;

import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.BlockPosRandomDeriver;

public class DeepslateBlockSource implements BlockSource {
    private static final int DEFAULT_MIN_Y = -8;
    private static final int MAX_Y = 0;
    private final BlockPosRandomDeriver field_34587;
    private final BlockState deepslateState;

    public DeepslateBlockSource(BlockPosRandomDeriver blockPosRandomDeriver, BlockState deepslateState) {
        this.field_34587 = blockPosRandomDeriver;
        this.deepslateState = deepslateState;
    }

    @Nullable
    @Override
    public BlockState apply(ChunkNoiseSampler sampler, int x, int y, int z) {
        if (y < -8) {
            return this.deepslateState;
        }

        if (y > 0) {
            return null;
        }

        double d = MathHelper.lerpFromProgress(y, -8.0F, 0.0F, 1.0F, 0.0F);
        AbstractRandom abstractRandom = this.field_34587.createRandom(x, y, z);
        return abstractRandom.nextFloat() < d ? this.deepslateState : null;
    }
}

