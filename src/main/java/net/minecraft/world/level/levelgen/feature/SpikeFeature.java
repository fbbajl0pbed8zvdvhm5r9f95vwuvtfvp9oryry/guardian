package net.minecraft.world.level.levelgen.feature;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import net.minecraft.world.phys.AABB;

public class SpikeFeature extends Feature<SpikeConfiguration> {
    public static final int NUMBER_OF_SPIKES = 10;
    private static final int SPIKE_DISTANCE = 42;
    private static final LoadingCache<Long, List<EndSpike>> SPIKE_CACHE;

    public SpikeFeature(Codec<SpikeConfiguration> codec) {
        super(codec);
    }

    public static List<EndSpike> getSpikesForLevel(WorldGenLevel worldGenLevel) {
        RandomSource randomSource = RandomSource.create(worldGenLevel.getSeed());
        long l = randomSource.nextLong() & 65535L;
        return (List)SPIKE_CACHE.getUnchecked(l);
    }

    public boolean place(FeaturePlaceContext<SpikeConfiguration> featurePlaceContext) {
        SpikeConfiguration spikeConfiguration = (SpikeConfiguration)featurePlaceContext.config();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        RandomSource randomSource = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        List<EndSpike> list = spikeConfiguration.getSpikes();
        if (list.isEmpty()) {
            list = getSpikesForLevel(worldGenLevel);
        }

        Iterator var7 = list.iterator();

        while(var7.hasNext()) {
            EndSpike endSpike = (EndSpike)var7.next();
            if (endSpike.isCenterWithinChunk(blockPos)) {
                this.placeSpike(worldGenLevel, randomSource, spikeConfiguration, endSpike);
            }
        }

        return true;
    }

    private void placeSpike(ServerLevelAccessor serverLevelAccessor, RandomSource randomSource, SpikeConfiguration spikeConfiguration, EndSpike endSpike) {
        int i = endSpike.getRadius();
        Iterator var6 = BlockPos.betweenClosed(new BlockPos(endSpike.getCenterX() - i, serverLevelAccessor.getMinBuildHeight(), endSpike.getCenterZ() - i), new BlockPos(endSpike.getCenterX() + i, endSpike.getHeight() + 10, endSpike.getCenterZ() + i)).iterator();

        while(true) {
            BlockPos blockPos2;
            while(var6.hasNext()) {
                blockPos2 = (BlockPos)var6.next();
                if (blockPos2.distToLowCornerSqr((double)endSpike.getCenterX(), (double)blockPos2.getY(), (double)endSpike.getCenterZ()) <= (double)(i * i + 1) && blockPos2.getY() < endSpike.getHeight()) {
                    this.setBlock(serverLevelAccessor, blockPos2, Blocks.OBSIDIAN.defaultBlockState());
                } else if (blockPos2.getY() > 65) {
                    this.setBlock(serverLevelAccessor, blockPos2, Blocks.AIR.defaultBlockState());
                }
            }

            if (endSpike.isGuarded()) {
                int j = true;
                int k = true;
                int l = true;
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(int m = -2; m <= 2; ++m) {
                    for(int n = -2; n <= 2; ++n) {
                        for(int o = 0; o <= 3; ++o) {
                            boolean bl = Mth.abs(m) == 2;
                            boolean bl2 = Mth.abs(n) == 2;
                            boolean bl3 = o == 3;
                            if (bl || bl2 || bl3) {
                                boolean bl4 = m == -2 || m == 2 || bl3;
                                boolean bl5 = n == -2 || n == 2 || bl3;
                                BlockState blockState = (BlockState)((BlockState)((BlockState)((BlockState)Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, bl4 && n != -2)).setValue(IronBarsBlock.SOUTH, bl4 && n != 2)).setValue(IronBarsBlock.WEST, bl5 && m != -2)).setValue(IronBarsBlock.EAST, bl5 && m != 2);
                                this.setBlock(serverLevelAccessor, mutableBlockPos.set(endSpike.getCenterX() + m, endSpike.getHeight() + o, endSpike.getCenterZ() + n), blockState);
                            }
                        }
                    }
                }
            }

            EndCrystal endCrystal = (EndCrystal)EntityType.END_CRYSTAL.create(serverLevelAccessor.getLevel());
            if (endCrystal != null) {
                endCrystal.setBeamTarget(spikeConfiguration.getCrystalBeamTarget());
                endCrystal.setInvulnerable(spikeConfiguration.isCrystalInvulnerable());
                endCrystal.moveTo((double)endSpike.getCenterX() + 0.5, (double)(endSpike.getHeight() + 1), (double)endSpike.getCenterZ() + 0.5, randomSource.nextFloat() * 360.0F, 0.0F);
                serverLevelAccessor.addFreshEntity(endCrystal);
                blockPos2 = endCrystal.blockPosition();
                this.setBlock(serverLevelAccessor, blockPos2.below(), Blocks.BEDROCK.defaultBlockState());
                this.setBlock(serverLevelAccessor, blockPos2, FireBlock.getState(serverLevelAccessor, blockPos2));
            }

            return;
        }
    }

    static {
        SPIKE_CACHE = CacheBuilder.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build(new SpikeCacheLoader());
    }

    public static class EndSpike {
        public static final Codec<EndSpike> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("centerX").orElse(0).forGetter((endSpike) -> {
                return endSpike.centerX;
            }), Codec.INT.fieldOf("centerZ").orElse(0).forGetter((endSpike) -> {
                return endSpike.centerZ;
            }), Codec.INT.fieldOf("radius").orElse(0).forGetter((endSpike) -> {
                return endSpike.radius;
            }), Codec.INT.fieldOf("height").orElse(0).forGetter((endSpike) -> {
                return endSpike.height;
            }), Codec.BOOL.fieldOf("guarded").orElse(false).forGetter((endSpike) -> {
                return endSpike.guarded;
            })).apply(instance, (Function5)(EndSpike::new));
        });
        private final int centerX;
        private final int centerZ;
        private final int radius;
        private final int height;
        private final boolean guarded;
        private final AABB topBoundingBox;

        public EndSpike(int i, int j, int k, int l, boolean bl) {
            this.centerX = i;
            this.centerZ = j;
            this.radius = k;
            this.height = l;
            this.guarded = bl;
            this.topBoundingBox = new AABB((double)(i - k), (double)DimensionType.MIN_Y, (double)(j - k), (double)(i + k), (double)DimensionType.MAX_Y, (double)(j + k));
        }

        public boolean isCenterWithinChunk(BlockPos blockPos) {
            return SectionPos.blockToSectionCoord(blockPos.getX()) == SectionPos.blockToSectionCoord(this.centerX) && SectionPos.blockToSectionCoord(blockPos.getZ()) == SectionPos.blockToSectionCoord(this.centerZ);
        }

        public int getCenterX() {
            return this.centerX;
        }

        public int getCenterZ() {
            return this.centerZ;
        }

        public int getRadius() {
            return this.radius;
        }

        public int getHeight() {
            return this.height;
        }

        public boolean isGuarded() {
            return this.guarded;
        }

        public AABB getTopBoundingBox() {
            return this.topBoundingBox;
        }
    }

    static class SpikeCacheLoader extends CacheLoader<Long, List<EndSpike>> {
        public List<EndSpike> load(Long long_) {
            IntArrayList intArrayList = Util.toShuffledList(IntStream.range(0, 10), RandomSource.create(long_));
            List<EndSpike> list = Lists.newArrayList();

            for(int i = 0; i < 10; ++i) {
                int j = Mth.floor(42.0 * Math.cos(2.0 * (-3.141592653589793 + 0.3141592653589793 * (double)i)));
                int k = Mth.floor(42.0 * Math.sin(2.0 * (-3.141592653589793 + 0.3141592653589793 * (double)i)));
                int l = intArrayList.get(i);
                int m = 2 + l / 3;
                int n = 76 + l * 3;
                boolean bl = l == 1 || l == 2;
                list.add(new EndSpike(j, k, m, n, bl));
            }

            return list;
        }
    }
}

