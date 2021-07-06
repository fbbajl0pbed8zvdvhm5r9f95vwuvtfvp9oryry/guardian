package net.minecraft.world.level.levelgen.surfacebuilders;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.Codec;
import java.util.Comparator;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public abstract class NetherCappedSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    private long seed;
    private ImmutableMap<BlockState, PerlinNoise> floorNoises = ImmutableMap.of();
    private ImmutableMap<BlockState, PerlinNoise> ceilingNoises = ImmutableMap.of();
    private PerlinNoise patchNoise;

    public NetherCappedSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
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
        int i = seaLevel + 1;
        int j = x & 15;
        int k = z & 15;
        int l = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int m = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        double d = 0.03125;
        boolean bl = this.patchNoise.getValue(x * 0.03125, 109.0, z * 0.03125) * 75.0 + random.nextDouble() > 0.0;
        BlockState blockState = this.ceilingNoises
            .entrySet()
            .stream()
            .max(Comparator.comparing(entry -> entry.getValue().getValue(x, seaLevel, z)))
            .get()
            .getKey();
        BlockState blockState2 = this.floorNoises
            .entrySet()
            .stream()
            .max(Comparator.comparing(entry -> entry.getValue().getValue(x, seaLevel, z)))
            .get()
            .getKey();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockState blockState3 = chunk.getBlockState(mutableBlockPos.set(j, 128, k));

        for (int n = 127; n >= minSurfaceLevel; n--) {
            mutableBlockPos.set(j, n, k);
            BlockState blockState4 = chunk.getBlockState(mutableBlockPos);
            if (blockState3.is(defaultBlock.getBlock()) && (blockState4.isAir() || blockState4 == defaultFluid)) {
                for (int o = 0; o < l; o++) {
                    mutableBlockPos.move(Direction.UP);
                    if (!chunk.getBlockState(mutableBlockPos).is(defaultBlock.getBlock())) {
                        break;
                    }

                    chunk.setBlockState(mutableBlockPos, blockState, false);
                }

                mutableBlockPos.set(j, n, k);
            }

            if ((blockState3.isAir() || blockState3 == defaultFluid) && blockState4.is(defaultBlock.getBlock())) {
                for (int p = 0; p < m && chunk.getBlockState(mutableBlockPos).is(defaultBlock.getBlock()); p++) {
                    if (bl && n >= i - 4 && n <= i + 1) {
                        chunk.setBlockState(mutableBlockPos, this.getPatchBlockState(), false);
                    } else {
                        chunk.setBlockState(mutableBlockPos, blockState2, false);
                    }

                    mutableBlockPos.move(Direction.DOWN);
                }
            }

            blockState3 = blockState4;
        }
    }

    /**
     * Initialize this surface builder with the current world seed.
     * This is called prior to {@link #apply}. In general, most subclasses cache the world seed and only re-initialize if the cached seed is different from the provided seed, for performance.
     */
    @Override
    public void initNoise(long seed) {
        if (this.seed != seed || this.patchNoise == null || this.floorNoises.isEmpty() || this.ceilingNoises.isEmpty()) {
            this.floorNoises = initPerlinNoises(this.getFloorBlockStates(), seed);
            this.ceilingNoises = initPerlinNoises(this.getCeilingBlockStates(), seed + this.floorNoises.size());
            this.patchNoise = new PerlinNoise(new WorldgenRandom(seed + this.floorNoises.size() + this.ceilingNoises.size()), ImmutableList.of(0));
        }

        this.seed = seed;
    }

    private static ImmutableMap<BlockState, PerlinNoise> initPerlinNoises(ImmutableList<BlockState> states, long seed) {
        Builder<BlockState, PerlinNoise> builder = new Builder<>();

        for (BlockState blockState : states) {
            builder.put(blockState, new PerlinNoise(new WorldgenRandom(seed), ImmutableList.of(-4)));
            seed++;
        }

        return builder.build();
    }

    protected abstract ImmutableList<BlockState> getFloorBlockStates();

    protected abstract ImmutableList<BlockState> getCeilingBlockStates();

    protected abstract BlockState getPatchBlockState();
}

