package net.minecraft.world.biome.source;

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
import net.minecraft.util.TopologicalSorts;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.gen.feature.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public abstract class BiomeSource implements BiomeSupplier {
    public static final Codec<BiomeSource> CODEC = Registry.BIOME_SOURCE.getCodec().dispatchStable(BiomeSource::getCodec, Function.identity());
    private final Set<Biome> biomes;
    private final List<BiomeSource.class_6827> field_34469;

    protected BiomeSource(Stream<Supplier<Biome>> stream) {
        this(stream.map(Supplier::get).distinct().collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> list) {
        this.biomes = new ObjectLinkedOpenHashSet<>(list);
        this.field_34469 = this.method_39525(list, true);
    }

    private List<BiomeSource.class_6827> method_39525(List<Biome> list, boolean bl) {
        Object2IntMap<PlacedFeature> object2IntMap = new Object2IntOpenHashMap<>();
        MutableInt mutableInt = new MutableInt(0);

        record class_6543(int featureIndex, int step, PlacedFeature feature) {
        }

        Comparator<class_6543> comparator = Comparator.comparingInt(class_6543::step).thenComparingInt(class_6543::featureIndex);
        Map<class_6543, Set<class_6543>> map = new TreeMap<>(comparator);
        int i = 0;

        for (Biome biome : list) {
            List<class_6543> list2 = Lists.newArrayList();
            List<List<Supplier<PlacedFeature>>> list3 = biome.getGenerationSettings().getFeatures();
            i = Math.max(i, list3.size());

            for (int j = 0; j < list3.size(); j++) {
                for (Supplier<PlacedFeature> supplier : list3.get(j)) {
                    PlacedFeature placedFeature = supplier.get();
                    list2.add(new class_6543(object2IntMap.computeIfAbsent(placedFeature, object -> mutableInt.getAndIncrement()), j, placedFeature));
                }
            }

            for (int k = 0; k < list2.size(); k++) {
                Set<class_6543> set = map.computeIfAbsent(list2.get(k), record -> new TreeSet<>(comparator));
                if (k < list2.size() - 1) {
                    set.add(list2.get(k + 1));
                }
            }
        }

        Set<class_6543> set2 = new TreeSet<>(comparator);
        Set<class_6543> set3 = new TreeSet<>(comparator);
        List<class_6543> list4 = Lists.newArrayList();

        for (class_6543 record : map.keySet()) {
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(record) && TopologicalSorts.sort(map, set2, set3, list4::add, record)) {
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
                            this.method_39525(list5, false);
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
        Builder<BiomeSource.class_6827> builder = ImmutableList.builder();

        for (int m = 0; m < i; m++) {
            int n = m;
            List<PlacedFeature> list6 = list4.stream().filter(record -> record.step() == n).map(class_6543::feature).collect(Collectors.toList());
            int o = list6.size();
            Object2IntMap<PlacedFeature> object2IntMap2 = new Object2IntOpenCustomHashMap<>(o, Util.identityHashStrategy());

            for (int p = 0; p < o; p++) {
                object2IntMap2.put(list6.get(p), p);
            }

            builder.add(new BiomeSource.class_6827(list6, object2IntMap2));
        }

        return builder.build();
    }

    protected abstract Codec<? extends BiomeSource> getCodec();

    public abstract BiomeSource withSeed(long seed);

    public Set<Biome> getBiomes() {
        return this.biomes;
    }

    public Set<Biome> getBiomesInArea(int x, int y, int z, int radius, MultiNoiseUtil.MultiNoiseSampler multiNoiseSampler) {
        int i = BiomeCoords.fromBlock(x - radius);
        int j = BiomeCoords.fromBlock(y - radius);
        int k = BiomeCoords.fromBlock(z - radius);
        int l = BiomeCoords.fromBlock(x + radius);
        int m = BiomeCoords.fromBlock(y + radius);
        int n = BiomeCoords.fromBlock(z + radius);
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
                    set.add(this.getBiome(u, v, w, multiNoiseSampler));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos locateBiome(int x, int y, int z, int radius, Predicate<Biome> predicate, Random random, MultiNoiseUtil.MultiNoiseSampler noiseSampler) {
        return this.locateBiome(x, y, z, radius, 1, predicate, random, false, noiseSampler);
    }

    @Nullable
    public BlockPos locateBiome(
        int x, int y, int z, int radius, int i, Predicate<Biome> predicate, Random random, boolean bl, MultiNoiseUtil.MultiNoiseSampler noiseSampler
    ) {
        int j = BiomeCoords.fromBlock(x);
        int k = BiomeCoords.fromBlock(z);
        int l = BiomeCoords.fromBlock(radius);
        int m = BiomeCoords.fromBlock(y);
        BlockPos blockPos = null;
        int n = 0;
        int o = bl ? 0 : l;
        int p = o;

        while (p <= l) {
            for (int q = SharedConstants.DEBUG_BIOME_SOURCE ? 0 : -p; q <= p; q += i) {
                boolean bl2 = Math.abs(q) == p;

                for (int r = -p; r <= p; r += i) {
                    if (bl) {
                        boolean bl3 = Math.abs(r) == p;
                        if (!bl3 && !bl2) {
                            continue;
                        }
                    }

                    int s = j + r;
                    int t = k + q;
                    if (predicate.test(this.getBiome(s, m, t, noiseSampler))) {
                        if (blockPos == null || random.nextInt(n + 1) == 0) {
                            blockPos = new BlockPos(BiomeCoords.toBlock(s), y, BiomeCoords.toBlock(t));
                            if (bl) {
                                return blockPos;
                            }
                        }

                        n++;
                    }
                }
            }

            p += i;
        }

        return blockPos;
    }

    @Override
    public abstract Biome getBiome(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler noise);

    public void addDebugInfo(List<String> info, BlockPos pos, MultiNoiseUtil.MultiNoiseSampler noiseSampler) {
    }

    public List<BiomeSource.class_6827> method_38115() {
        return this.field_34469;
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, "fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "checkerboard", CheckerboardBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "the_end", TheEndBiomeSource.CODEC);
    }

    public record class_6827(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
    }
}

