package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class DefaultSurfaceBuilder implements SurfaceBuilder<SurfaceBuilderConfiguration> {
    @Override
    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        int l,
        long m,
        SurfaceBuilderConfiguration surfaceBuilderConfiguration
    ) {
        this.build(
            random,
            chunkAccess,
            biome,
            i,
            j,
            k,
            d,
            surfaceBuilderConfiguration.getTopMaterial(),
            surfaceBuilderConfiguration.getUnderMaterial(),
            surfaceBuilderConfiguration.getUnderwaterMaterial(),
            l
        );
    }

    protected void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        BlockState blockState3,
        int l
    ) {
        BlockState blockState4 = blockState;
        BlockState blockState5 = blockState2;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int m = -1;
        int n = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int o = i & 15;
        int p = j & 15;
        this.placeBedrock(random, chunkAccess, mutable, o, p);

        for (int q = k; q >= 0; q--) {
            mutable.set(o, q, p);
            BlockState blockState6 = chunkAccess.getBlockState(mutable);
            if (blockState6.isAir()) {
                m = -1;
            } else if (blockState6.getBlock() == Blocks.STONE) {
                if (m == -1) {
                    if (n <= 0) {
                        blockState4 = Blocks.AIR.defaultState();
                        blockState5 = Blocks.STONE.defaultState();
                    } else if (q >= l - 4 && q <= l + 1) {
                        blockState4 = blockState;
                        blockState5 = blockState2;
                    }

                    if (q < l && (blockState4 == null || blockState4.isAir())) {
                        if (biome.getTemperature(mutable.set(i, q, j)) < 0.15F) {
                            blockState4 = Blocks.ICE.defaultState();
                        } else {
                            blockState4 = Blocks.WATER.defaultState();
                        }

                        mutable.set(o, q, p);
                    }

                    m = n;
                    if (q >= l - 1) {
                        chunkAccess.setBlockState(mutable, blockState4);
                    } else if (q < l - 7 - n) {
                        blockState4 = Blocks.AIR.defaultState();
                        blockState5 = Blocks.STONE.defaultState();
                        chunkAccess.setBlockState(mutable, blockState3);
                    } else {
                        chunkAccess.setBlockState(mutable, blockState5);
                    }
                } else if (m > 0) {
                    m--;
                    chunkAccess.setBlockState(mutable, blockState5);
                    if (m == 0 && blockState5.getBlock() == Blocks.SAND && n > 1) {
                        m = random.nextInt(4) + Math.max(0, q - 63);
                        blockState5 = blockState5.getBlock() == Blocks.RED_SAND ? Blocks.RED_SANDSTONE.defaultState() : Blocks.SANDSTONE.defaultState();
                    }
                }
            }
        }
    }
}

