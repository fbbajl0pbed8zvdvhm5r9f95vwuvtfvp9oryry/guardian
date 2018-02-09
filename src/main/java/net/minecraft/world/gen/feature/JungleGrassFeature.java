package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class JungleGrassFeature extends Feature<FeatureConfiguration> {
    public static final BlockState state = Blocks.GRASS.defaultState();

    public BlockState pickPlant(Random random) {
        return random.nextInt(4) == 0 ? Blocks.FERN.defaultState() : Blocks.GRASS.defaultState();
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        BlockState blockState = this.pickPlant(random);

        for (BlockState blockState2 = worldAccess.getBlockState(blockPos);
            (blockState2.getMaterial() == Material.AIR || blockState2.getMaterial() == Material.LEAVES) && blockPos.getY() > 0;
            blockState2 = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        int i = 0;

        for (int j = 0; j < 128; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && blockState.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }
}

