package net.minecraft.world.gen.feature.decorator;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ContiguousSet;
import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Lists;
import com.google.common.collect.Range;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.EndExitPortalFeature;
import net.minecraft.world.gen.feature.EndPillarFeature;

public class EndIslandDecorator extends FeatureDecorator {
    private static final LoadingCache<Long, EndPillarFeature.Instance[]> PILLAR_CACHE = CacheBuilder.newBuilder()
        .expireAfterWrite(5L, TimeUnit.MINUTES)
        .build(new EndIslandDecorator.PillarCacheLoader());
    private final EndPillarFeature pillarFeature = new EndPillarFeature();
    private final EndExitPortalFeature pillar = new EndExitPortalFeature(false);

    @Override
    protected void decorate(Biome biome) {
        this.placeVeins();
        EndPillarFeature.Instance[] instances = getPillars(this.world);

        for (EndPillarFeature.Instance instance : instances) {
            if (instance.isCenterInsideChunk(this.pos)) {
                this.pillarFeature.prime(instance);
                this.pillarFeature.place(this.world, this.random, this.world.getHeight(new BlockPos(instance.getCenterX(), 0, instance.getCenterZ())));
            }
        }

        if (this.pos.getX() == EndExitPortalFeature.CORNER_POS.getX() && this.pos.getZ() == EndExitPortalFeature.CORNER_POS.getZ()) {
            this.pillar.place(this.world, this.random, this.world.getHeight(EndExitPortalFeature.PORTAL_POS));
        }
    }

    public static EndPillarFeature.Instance[] getPillars(World world) {
        Random random = new Random(world.getSeed());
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
                instances[i] = new EndPillarFeature.Instance(j, k, 2 + l / 3, 12 + l * 3, l > 5);
            }

            return instances;
        }
    }
}

