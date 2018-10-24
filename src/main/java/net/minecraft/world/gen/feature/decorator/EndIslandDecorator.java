package net.minecraft.world.gen.feature.decorator;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ContiguousSet;
import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Lists;
import com.google.common.collect.Range;
import com.mojang.datafixers.Dynamic;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.Feature;

public class EndIslandDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    private static final LoadingCache<Long, EndPillarFeature.Instance[]> PILLAR_CACHE = CacheBuilder.newBuilder()
        .expireAfterWrite(5L, TimeUnit.MINUTES)
        .build(new EndIslandDecorator.PillarCacheLoader());

    public EndIslandDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        EndPillarFeature.Instance[] instances = getPillars(worldAccess);
        boolean bl = false;

        for (EndPillarFeature.Instance instance : instances) {
            if (instance.isCenterInsideChunk(blockPos)) {
                ((EndPillarFeature)feature).prime(instance);
                bl |= ((EndPillarFeature)feature)
                    .place(worldAccess, chunkGenerator, random, new BlockPos(instance.getCenterX(), 45, instance.getCenterZ()), Configuration.NONE);
            }
        }

        return bl;
    }

    public static EndPillarFeature.Instance[] getPillars(WorldAccess worldAccess) {
        Random random = new Random(worldAccess.getSeed());
        long l = random.nextLong() & 65535L;
        return PILLAR_CACHE.getUnchecked(l);
    }

    static class PillarCacheLoader extends CacheLoader<Long, EndPillarFeature.Instance[]> {
        private PillarCacheLoader() {
        }

        public EndPillarFeature.Instance[] load(Long long_) throws Exception {
            List<Integer> list = Lists.newArrayList(ContiguousSet.create(Range.closedOpen(0, 10), DiscreteDomain.integers()));
            Collections.shuffle(list, new Random(long_));
            EndPillarFeature.Instance[] instances = new EndPillarFeature.Instance[10];

            for (int i = 0; i < 10; i++) {
                int j = (int)(42.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int k = (int)(42.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int l = list.get(i);
                int m = 2 + l / 3;
                int n = 76 + l * 3;
                boolean bl = l == 1 || l == 2;
                instances[i] = new EndPillarFeature.Instance(j, k, m, n, bl);
            }

            return instances;
        }
    }
}

