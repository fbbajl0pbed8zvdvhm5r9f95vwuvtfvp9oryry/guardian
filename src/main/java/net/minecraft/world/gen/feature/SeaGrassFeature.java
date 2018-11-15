package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallSeaGrassBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;

public class SeaGrassFeature extends Feature<NoiseCountDecoratorConfiguration> {
    public SeaGrassFeature(Function<Dynamic<?>, ? extends NoiseCountDecoratorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        NoiseCountDecoratorConfiguration noiseCountDecoratorConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < noiseCountDecoratorConfiguration.ratio; j++) {
            int k = random.nextInt(8) - random.nextInt(8);
            int l = random.nextInt(8) - random.nextInt(8);
            int m = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR, blockPos.getX() + k, blockPos.getZ() + l);
            BlockPos blockPos2 = new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l);
            if (worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                boolean bl = random.nextDouble() < noiseCountDecoratorConfiguration.noise;
                BlockState blockState = bl ? Blocks.TALL_SEAGRASS.defaultState() : Blocks.SEA_GRASS.defaultState();
                if (blockState.canSurvive(worldAccess, blockPos2)) {
                    if (bl) {
                        BlockState blockState2 = blockState.set(TallSeaGrassBlock.HALF, Half.UPPER);
                        BlockPos blockPos3 = blockPos2.up();
                        if (worldAccess.getBlockState(blockPos3).getBlock() == Blocks.WATER) {
                            worldAccess.setBlockState(blockPos2, blockState, 2);
                            worldAccess.setBlockState(blockPos3, blockState2, 2);
                        }
                    } else {
                        worldAccess.setBlockState(blockPos2, blockState, 2);
                    }

                    i++;
                }
            }
        }

        return i > 0;
    }
}

