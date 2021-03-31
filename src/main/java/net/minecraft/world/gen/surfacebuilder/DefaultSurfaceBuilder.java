package net.minecraft.world.gen.surfacebuilder;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;

public class DefaultSurfaceBuilder extends SurfaceBuilder<TernarySurfaceConfig> {
    private static final int field_31700 = 50;

    public DefaultSurfaceBuilder(Codec<TernarySurfaceConfig> codec) {
        super(codec);
    }

    public void generate(
        Random random,
        Chunk chunk,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        TernarySurfaceConfig ternarySurfaceConfig
    ) {
        this.generate(
            random,
            chunk,
            biome,
            i,
            j,
            k,
            d,
            blockState,
            blockState2,
            ternarySurfaceConfig.getTopMaterial(),
            ternarySurfaceConfig.getUnderMaterial(),
            ternarySurfaceConfig.getUnderwaterMaterial(),
            l
        );
    }

    protected void generate(
        Random random,
        Chunk chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState fluidBlock,
        BlockState topBlock,
        BlockState underBlock,
        BlockState underwaterBlock,
        int seaLevel
    ) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        if (i == 0) {
            boolean bl = false;

            for (int j = height; j >= 50; j--) {
                mutable.set(x, j, z);
                BlockState blockState = chunk.getBlockState(mutable);
                if (blockState.isAir()) {
                    bl = false;
                } else if (blockState.isOf(defaultBlock.getBlock())) {
                    if (!bl) {
                        BlockState blockState2;
                        if (j >= seaLevel) {
                            blockState2 = Blocks.AIR.getDefaultState();
                        } else if (j == seaLevel - 1) {
                            blockState2 = biome.getTemperature(mutable) < 0.15F ? Blocks.ICE.getDefaultState() : fluidBlock;
                        } else if (j >= seaLevel - (7 + i)) {
                            blockState2 = defaultBlock;
                        } else {
                            blockState2 = underwaterBlock;
                        }

                        chunk.setBlockState(mutable, blockState2, false);
                    }

                    bl = true;
                }
            }
        } else {
            BlockState blockState6 = underBlock;
            int k = -1;

            for (int l = height; l >= 50; l--) {
                mutable.set(x, l, z);
                BlockState blockState7 = chunk.getBlockState(mutable);
                if (blockState7.isAir()) {
                    k = -1;
                } else if (blockState7.isOf(defaultBlock.getBlock())) {
                    if (k == -1) {
                        k = i;
                        BlockState blockState8;
                        if (l >= seaLevel + 2) {
                            blockState8 = topBlock;
                        } else if (l >= seaLevel - 1) {
                            blockState6 = underBlock;
                            blockState8 = topBlock;
                        } else if (l >= seaLevel - 4) {
                            blockState6 = underBlock;
                            blockState8 = underBlock;
                        } else if (l >= seaLevel - (7 + i)) {
                            blockState8 = blockState6;
                        } else {
                            blockState6 = defaultBlock;
                            blockState8 = underwaterBlock;
                        }

                        chunk.setBlockState(mutable, blockState8, false);
                    } else if (k > 0) {
                        k--;
                        chunk.setBlockState(mutable, blockState6, false);
                        if (k == 0 && blockState6.isOf(Blocks.SAND) && i > 1) {
                            k = random.nextInt(4) + Math.max(0, l - seaLevel);
                            blockState6 = blockState6.isOf(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.getDefaultState() : Blocks.SANDSTONE.getDefaultState();
                        }
                    }
                }
            }
        }
    }
}

