package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class CarvingMaskDecorator extends FeatureDecorator<CarvingMaskDecoratorConfiguration> {
    public CarvingMaskDecorator(Function<Dynamic<?>, ? extends CarvingMaskDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CarvingMaskDecoratorConfiguration carvingMaskDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        ChunkAccess chunkAccess = worldAccess.getChunk(blockPos);
        ChunkPos chunkPos = chunkAccess.getPos();
        BitSet bitSet = chunkAccess.getCarvingMask(carvingMaskDecoratorConfiguration.step);

        for (int i = 0; i < bitSet.length(); i++) {
            if (bitSet.get(i) && random.nextFloat() < carvingMaskDecoratorConfiguration.probability) {
                int j = i & 15;
                int k = i >> 4 & 15;
                int l = i >> 8;
                feature.place(
                    worldAccess, chunkGenerator, random, new BlockPos(chunkPos.getMinBlockPosX() + j, l, chunkPos.getMinBlockPosZ() + k), configuration
                );
            }
        }

        return true;
    }
}

