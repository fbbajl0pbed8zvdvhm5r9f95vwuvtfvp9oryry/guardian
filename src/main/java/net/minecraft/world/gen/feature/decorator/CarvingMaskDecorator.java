package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class CarvingMaskDecorator extends FeatureDecorator<CarvingMaskDecoratorConfiguration> {
    public CarvingMaskDecorator(Function<Dynamic<?>, ? extends CarvingMaskDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        CarvingMaskDecoratorConfiguration carvingMaskDecoratorConfiguration,
        BlockPos blockPos
    ) {
        ChunkAccess chunkAccess = worldAccess.m_13730734(blockPos);
        ChunkPos chunkPos = chunkAccess.getPos();
        BitSet bitSet = chunkAccess.getCarvingMask(carvingMaskDecoratorConfiguration.step);
        return IntStream.range(0, bitSet.length())
            .filter(i -> bitSet.get(i) && random.nextFloat() < carvingMaskDecoratorConfiguration.probability)
            .mapToObj(i -> {
                int j = i & 15;
                int k = i >> 4 & 15;
                int l = i >> 8;
                return new BlockPos(chunkPos.getMinBlockPosX() + j, l, chunkPos.getMinBlockPosZ() + k);
            });
    }
}

