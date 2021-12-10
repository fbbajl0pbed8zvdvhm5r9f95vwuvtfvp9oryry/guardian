package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.util.Graph;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public abstract class BiomeSource implements BiomeResolver {
    public static final Codec<BiomeSource> CODEC = Registry.BIOME_SOURCE.byNameCodec().dispatchStable(BiomeSource::codec, Function.identity());
    private final Set<Biome> possibleBiomes;
    private final List<BiomeSource.StepFeatureData> featuresPerStep;

    protected BiomeSource(Stream<Supplier<Biome>> possibleBiomes) {
        this(possibleBiomes.map(Supplier::get).distinct().collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> possibleBiomes) {
        this.possibleBiomes = new ObjectLinkedOpenHashSet<>(possibleBiomes);
        this.featuresPerStep = this.buildFeaturesPerStep(possibleBiomes, true);
    }

    private List<BiomeSource.StepFeatureData> buildFeaturesPerStep(List<Biome> list, boolean bl) {
        Object2IntMap<PlacedFeature> object2IntMap = new Object2IntOpenHashMap<>();
        MutableInt mutableInt = new MutableInt(0);

        record FeatureData(int featureIndex, int step, PlacedFeature feature) {
        }

        Comparator<FeatureData> comparator = Comparator.comparingInt(FeatureData::step).thenComparingInt(FeatureData::featureIndex);
        Map<FeatureData, Set<FeatureData>> map = new TreeMap<>(comparator);
        int i = 0;

        for (Biome biome : list) {
            List<FeatureData> list2 = Lists.newArrayList();
            List<List<Supplier<PlacedFeature>>> list3 = biome.getGenerationSettings().features();
            i = Math.max(i, list3.size());

            for (int j = 0; j < list3.size(); j++) {
                for (Supplier<PlacedFeature> supplier : list3.get(j)) {
                    PlacedFeature placedFeature = supplier.get();
                    list2.add(new FeatureData(object2IntMap.computeIfAbsent(placedFeature, object -> mutableInt.getAndIncrement()), j, placedFeature));
                }
            }

            for (int k = 0; k < list2.size(); k++) {
                Set<FeatureData> set = map.computeIfAbsent(list2.get(k), featureData -> new TreeSet<>(comparator));
                if (k < list2.size() - 1) {
                    set.add(list2.get(k + 1));
                }
            }
        }

        Set<FeatureData> set2 = new TreeSet<>(comparator);
        Set<FeatureData> set3 = new TreeSet<>(comparator);
        List<FeatureData> list4 = Lists.newArrayList();

        for (FeatureData featureData : map.keySet()) {
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(featureData) && Graph.depthFirstSearch(map, set2, set3, list4::add, featureData)) {
                if (!bl) {
                    throw new IllegalStateException("Feature order cycle found");
                }

                List<Biome> list5 = new ArrayList<>(list);

                int l;
                do {
                    l = list5.size();
                    ListIterator<Biome> listIterator = list5.listIterator();

                    while (listIterator.hasNext()) {
                        Biome biome2 = listIterator.next();
                        listIterator.remove();

                        try {
                            this.buildFeaturesPerStep(list5, false);
                        } catch (IllegalStateException illegalStateException) {
                            continue;
                        }

                        listIterator.add(biome2);
                    }
                } while (l != list5.size());

                throw new IllegalStateException("Feature order cycle found, involved biomes: " + list5);
            }
        }

        Collections.reverse(list4);
        Builder<BiomeSource.StepFeatureData> builder = ImmutableList.builder();

        for (int m = 0; m < i; m++) {
            int n = m;
            List<PlacedFeature> list6 = list4.stream().filter(featureData -> featureData.step() == n).map(FeatureData::feature).collect(Collectors.toList());
            int o = list6.size();
            Object2IntMap<PlacedFeature> object2IntMap2 = new Object2IntOpenCustomHashMap<>(o, Util.identityStrategy());

            for (int p = 0; p < o; p++) {
                object2IntMap2.put(list6.get(p), p);
            }

            builder.add(new BiomeSource.StepFeatureData(list6, object2IntMap2));
        }

        return builder.build();
    }

    protected abstract Codec<? extends BiomeSource> codec();

    public abstract BiomeSource withSeed(long seed);

    public Set<Biome> possibleBiomes() {
        return this.possibleBiomes;
    }

    public Set<Biome> getBiomesWithin(int x, int y, int z, int radius, Climate.Sampler sampler) {
        int i = QuartPos.fromBlock(x - radius);
        int j = QuartPos.fromBlock(y - radius);
        int k = QuartPos.fromBlock(z - radius);
        int l = QuartPos.fromBlock(x + radius);
        int m = QuartPos.fromBlock(y + radius);
        int n = QuartPos.fromBlock(z + radius);
        int o = l - i + 1;
        int p = m - j + 1;
        int q = n - k + 1;
        Set<Biome> set = Sets.newHashSet();

        for (int r = 0; r < q; r++) {
            for (int s = 0; s < o; s++) {
                for (int t = 0; t < p; t++) {
                    int u = i + s;
                    int v = j + t;
                    int w = k + r;
                    set.add(this.getNoiseBiome(u, v, w, sampler));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int x, int y, int z, int radius, Predicate<Biome> biomes, Random random, Climate.Sampler sampler) {
        return this.findBiomeHorizontal(x, y, z, radius, 1, biomes, random, false, sampler);
    }

    @Nullable
    public BlockPos findBiomeHorizontal(
        int x, int y, int z, int radius, int increment, Predicate<Biome> biomes, Random random, boolean findClosest, Climate.Sampler sampler
    ) {
        int i = QuartPos.fromBlock(x);
        int j = QuartPos.fromBlock(z);
        int k = QuartPos.fromBlock(radius);
        int l = QuartPos.fromBlock(y);
        BlockPos blockPos = null;
        int m = 0;
        int n = findClosest ? 0 : k;
        int o = n;

        while (o <= k) {
            for (int p = SharedConstants.debugGenerateSquareTerrainWithoutNoise ? 0 : -o; p <= o; p += increment) {
                boolean bl = Math.abs(p) == o;

                for (int q = -o; q <= o; q += increment) {
                    if (findClosest) {
                        boolean bl2 = Math.abs(q) == o;
                        if (!bl2 && !bl) {
                            continue;
                        }
                    }

                    int r = i + q;
                    int s = j + p;
                    if (biomes.test(this.getNoiseBiome(r, l, s, sampler))) {
                        if (blockPos == null || random.nextInt(m + 1) == 0) {
                            blockPos = new BlockPos(QuartPos.toBlock(r), y, QuartPos.toBlock(s));
                            if (findClosest) {
                                return blockPos;
                            }
                        }

                        m++;
                    }
                }
            }

            o += increment;
        }

        return blockPos;
    }

    @Override
    public abstract Biome getNoiseBiome(int i, int j, int k, Climate.Sampler sampler);

    public void addMultinoiseDebugInfo(List<String> list, BlockPos blockPos, Climate.Sampler sampler) {
    }

    public List<BiomeSource.StepFeatureData> featuresPerStep() {
        return this.featuresPerStep;
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, "fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "the_end", TheEndBiomeSource.CODEC);
    }

    public record StepFeatureData(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
    }
}

