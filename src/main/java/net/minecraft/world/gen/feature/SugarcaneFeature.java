package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class SugarcaneFeature extends Feature<FlowerConfiguration> {
    public SugarcaneFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < 20; j++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
            if (worldAccess.isAir(blockPos2)) {
                BlockPos blockPos3 = blockPos2.down();
                if (worldAccess.getFluidState(blockPos3.west()).is(FluidTags.WATER)
                    || worldAccess.getFluidState(blockPos3.east()).is(FluidTags.WATER)
                    || worldAccess.getFluidState(blockPos3.north()).is(FluidTags.WATER)
                    || worldAccess.getFluidState(blockPos3.south()).is(FluidTags.WATER)) {
                    int k = 2 + random.nextInt(random.nextInt(3) + 1);

                    for (int l = 0; l < k; l++) {
                        if (Blocks.REEDS.defaultState().canSurvive(worldAccess, blockPos2)) {
                            worldAccess.setBlockState(blockPos2.up(l), Blocks.REEDS.defaultState(), 2);
                            i++;
                        }
                    }
                }
            }
        }

        return i > 0;
    }
}

