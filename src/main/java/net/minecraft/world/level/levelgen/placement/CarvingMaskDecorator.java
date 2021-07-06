package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public class CarvingMaskDecorator extends FeatureDecorator<CarvingMaskDecoratorConfiguration> {
    public CarvingMaskDecorator(Codec<CarvingMaskDecoratorConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    public Stream<BlockPos> getPositions(DecorationContext helper, Random random, CarvingMaskDecoratorConfiguration config, BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        BitSet bitSet = helper.getCarvingMask(chunkPos, config.step);
        return IntStream.range(0, bitSet.length()).filter(bitSet::get).mapToObj(packed -> {
            int i = packed & 15;
            int j = packed >> 4 & 15;
            int k = packed >> 8;
            return new BlockPos(chunkPos.getMinBlockX() + i, k, chunkPos.getMinBlockZ() + j);
        });
    }
}

