package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class DefaultSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    public DefaultSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this surface builder. Surface builders are ran for each x/z position within a chunk, and only have access to the single chunk (and in general, do not process anything other than the x/z column they are considering).
     * At this point during level generation, the chunk (in general) will consist just of air, the {@code defaultBlock} and {@code defaultFluid}.
     * 
     * @param random A seeded random to use during surface placement
     * @param x The x position, in global block coordinates.
     * @param z The z position, in global block coordinates
     * @param height The initial height to place surfaces from. Some surface builders may place above this (i.e. icebergs) for extra surface decoration.
     * @param noise A noise value which is sampled once per x/z position. Used to place patches of different surface material.
     * @param defaultBlock The default block state used by the chunk generator
     * @param defaultFluid The default fluid state used by the chunk generator
     * @param seaLevel The chunk generator's sea level
     * @param seed The world seed.
     * @param config The individual surface builder's configuration
     */
    public void apply(
        Random random,
        ChunkAccess chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int seaLevel,
        int minSurfaceLevel,
        long seed,
        SurfaceBuilderBaseConfiguration config
    ) {
        this.apply(
            random,
            chunk,
            biome,
            x,
            z,
            height,
            noise,
            defaultBlock,
            defaultFluid,
            config.getTopMaterial(),
            config.getUnderMaterial(),
            config.getUnderwaterMaterial(),
            seaLevel,
            minSurfaceLevel
        );
    }

    /**
     * Builds the default surface, using the three block states from the surface builder's configuration.
     * This is used by multiple surface builders with specific block states, to build surfaces based on other noise, for example.
     */
    protected void apply(
        Random random,
        ChunkAccess chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        BlockState topMaterial,
        BlockState underMaterial,
        BlockState underwaterMaterial,
        int seaLevel,
        int minSurfaceLevel
    ) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        if (i == 0) {
            boolean bl = false;

            for (int j = height; j >= minSurfaceLevel; j--) {
                mutableBlockPos.set(x, j, z);
                BlockState blockState = chunk.getBlockState(mutableBlockPos);
                if (blockState.isAir()) {
                    bl = false;
                } else if (blockState.is(defaultBlock.getBlock())) {
                    if (!bl) {
                        BlockState blockState2;
                        if (j >= seaLevel) {
                            blockState2 = Blocks.AIR.defaultBlockState();
                        } else if (j == seaLevel - 1) {
                            blockState2 = biome.getTemperature(mutableBlockPos) < 0.15F ? Blocks.ICE.defaultBlockState() : defaultFluid;
                        } else if (j >= seaLevel - (7 + i)) {
                            blockState2 = defaultBlock;
                        } else {
                            blockState2 = underwaterMaterial;
                        }

                        chunk.setBlockState(mutableBlockPos, blockState2, false);
                    }

                    bl = true;
                }
            }
        } else {
            BlockState blockState6 = underMaterial;
            int k = -1;

            for (int l = height; l >= minSurfaceLevel; l--) {
                mutableBlockPos.set(x, l, z);
                BlockState blockState7 = chunk.getBlockState(mutableBlockPos);
                if (blockState7.isAir()) {
                    k = -1;
                } else if (blockState7.is(defaultBlock.getBlock())) {
                    if (k == -1) {
                        k = i;
                        BlockState blockState8;
                        if (l >= seaLevel + 2) {
                            blockState8 = topMaterial;
                        } else if (l >= seaLevel - 1) {
                            blockState6 = underMaterial;
                            blockState8 = topMaterial;
                        } else if (l >= seaLevel - 4) {
                            blockState6 = underMaterial;
                            blockState8 = underMaterial;
                        } else if (l >= seaLevel - (7 + i)) {
                            blockState8 = blockState6;
                        } else {
                            blockState6 = defaultBlock;
                            blockState8 = underwaterMaterial;
                        }

                        chunk.setBlockState(mutableBlockPos, blockState8, false);
                    } else if (k > 0) {
                        k--;
                        chunk.setBlockState(mutableBlockPos, blockState6, false);
                        if (k == 0 && blockState6.is(Blocks.SAND) && i > 1) {
                            k = random.nextInt(4) + Math.max(0, l - seaLevel);
                            blockState6 = blockState6.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                        }
                    }
                }
            }
        }
    }
}

