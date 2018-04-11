package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class JungleTreeFeature extends TreeFeature {
    private final int f_86990391 = this.baseHeight;

    public JungleTreeFeature(boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2) {
        super(bl, i, blockState, blockState2, bl2);
    }

    @Override
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        this.baseHeight = this.f_86990391 + random.nextInt(7);
        return super.place(worldAccess, chunkGenerator, random, blockPos, featureConfiguration);
    }
}

