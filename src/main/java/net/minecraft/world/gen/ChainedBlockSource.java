package net.minecraft.world.gen;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;

public class ChainedBlockSource implements BlockSource {
    private final List<BlockSource> samplers;

    public ChainedBlockSource(List<BlockSource> samplers) {
        this.samplers = samplers;
    }

    @Nullable
    @Override
    public BlockState apply(ChunkNoiseSampler sampler, int x, int y, int z) {
        for (BlockSource blockSource : this.samplers) {
            BlockState blockState = blockSource.apply(sampler, x, y, z);
            if (blockState != null) {
                return blockState;
            }
        }

        return null;
    }
}

