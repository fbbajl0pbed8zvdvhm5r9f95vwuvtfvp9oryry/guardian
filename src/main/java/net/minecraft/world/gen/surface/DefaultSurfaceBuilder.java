package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class DefaultSurfaceBuilder extends SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    public DefaultSurfaceBuilder(Function<Dynamic<?>, ? extends BaseSurfaceBuilderConfiguration> function) {
        super(function);
    }

    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        BaseSurfaceBuilderConfiguration baseSurfaceBuilderConfiguration
    ) {
        this.build(
            random,
            chunkAccess,
            biome,
            i,
            j,
            k,
            d,
            blockState,
            blockState2,
            baseSurfaceBuilderConfiguration.getTopMaterial(),
            baseSurfaceBuilderConfiguration.getUnderMaterial(),
            baseSurfaceBuilderConfiguration.getUnderwaterMaterial(),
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
        BlockState blockState4,
        BlockState blockState5,
        int l
    ) {
        BlockState blockState6 = blockState3;
        BlockState blockState7 = blockState4;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int m = -1;
        int n = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int o = i & 15;
        int p = j & 15;

        for (int q = k; q >= 0; q--) {
            mutable.set(o, q, p);
            BlockState blockState8 = chunkAccess.getBlockState(mutable);
            if (blockState8.isAir()) {
                m = -1;
            } else if (blockState8.getBlock() == blockState.getBlock()) {
                if (m == -1) {
                    if (n <= 0) {
                        blockState6 = Blocks.AIR.defaultState();
                        blockState7 = blockState;
                    } else if (q >= l - 4 && q <= l + 1) {
                        blockState6 = blockState3;
                        blockState7 = blockState4;
                    }

                    if (q < l && (blockState6 == null || blockState6.isAir())) {
                        if (biome.getTemperature(mutable.set(i, q, j)) < 0.15F) {
                            blockState6 = Blocks.ICE.defaultState();
                        } else {
                            blockState6 = blockState2;
                        }

                        mutable.set(o, q, p);
                    }

                    m = n;
                    if (q >= l - 1) {
                        chunkAccess.setBlockState(mutable, blockState6, false);
                    } else if (q < l - 7 - n) {
                        blockState6 = Blocks.AIR.defaultState();
                        blockState7 = blockState;
                        chunkAccess.setBlockState(mutable, blockState5, false);
                    } else {
                        chunkAccess.setBlockState(mutable, blockState7, false);
                    }
                } else if (m > 0) {
                    m--;
                    chunkAccess.setBlockState(mutable, blockState7, false);
                    if (m == 0 && blockState7.getBlock() == Blocks.SAND && n > 1) {
                        m = random.nextInt(4) + Math.max(0, q - 63);
                        blockState7 = blockState7.getBlock() == Blocks.RED_SAND ? Blocks.RED_SANDSTONE.defaultState() : Blocks.SANDSTONE.defaultState();
                    }
                }
            }
        }
    }
}

