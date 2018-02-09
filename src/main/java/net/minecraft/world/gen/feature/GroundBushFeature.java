package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class GroundBushFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private final BlockState leaves;
    private final BlockState log;

    public GroundBushFeature(BlockState blockState, BlockState blockState2) {
        super(false);
        this.log = blockState;
        this.leaves = blockState2;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        for (BlockState blockState = worldAccess.getBlockState(blockPos);
            (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 0;
            blockState = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        Block block = worldAccess.getBlockState(blockPos).getBlock();
        if (Block.isDirt(block) || block == Blocks.GRASS_BLOCK) {
            blockPos = blockPos.up();
            this.setBlockState(worldAccess, blockPos, this.log);

            for (int i = blockPos.getY(); i <= blockPos.getY() + 2; i++) {
                int j = i - blockPos.getY();
                int k = 2 - j;

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k; l++) {
                    int m = l - blockPos.getX();

                    for (int n = blockPos.getZ() - k; n <= blockPos.getZ() + k; n++) {
                        int o = n - blockPos.getZ();
                        if (Math.abs(m) != k || Math.abs(o) != k || random.nextInt(2) != 0) {
                            BlockPos blockPos2 = new BlockPos(l, i, n);
                            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                            if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                                this.setBlockState(worldAccess, blockPos2, this.leaves);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

