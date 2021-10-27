package net.minecraft.world.biome.source;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.util.TopologicalSorts;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public abstract class BiomeSource {
    public static final Codec<BiomeSource> CODEC = Registry.BIOME_SOURCE.dispatchStable(BiomeSource::getCodec, Function.identity());
    private final List<Biome> biomes;
    private final ImmutableList<ImmutableList<ConfiguredFeature<?, ?>>> field_34469;

    protected BiomeSource(Stream<Supplier<Biome>> stream) {
        this(stream.map(Supplier::get).distinct().collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> list) {
        this.biomes = list;
        Object2IntMap<ConfiguredFeature<?, ?>> object2IntMap = new Object2IntOpenHashMap<>();
        MutableInt mutableInt = new MutableInt(0);

        record class_6543(int featureIndex, int step, ConfiguredFeature<?, ?> feature) {
        }

        Comparator<class_6543> comparator = Comparator.comparingInt(class_6543::step).thenComparingInt(class_6543::featureIndex);
        Map<class_6543, Set<class_6543>> map = new TreeMap<>(comparator);
        int i = 0;

        for (Biome biome : list) {
            List<class_6543> list2 = Lists.newArrayList();
            List<List<Supplier<ConfiguredFeature<?, ?>>>> list3 = biome.getGenerationSettings().getFeatures();
            i = Math.max(i, list3.size());

            for (int j = 0; j < list3.size(); j++) {
                for (Supplier<ConfiguredFeature<?, ?>> supplier : list3.get(j)) {
                    ConfiguredFeature<?, ?> configuredFeature = supplier.get();
                    list2.add(new class_6543(object2IntMap.computeIfAbsent(configuredFeature, object -> mutableInt.getAndIncrement()), j, configuredFeature));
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
                Collections.reverse(list4);
                throw new IllegalStateException(
                    "Feature order cycle found: " + list4.stream().filter(set3::contains).map(Object::toString).collect(Collectors.joining(", "))
                );
            }
        }

        Collections.reverse(list4);
        Builder<ImmutableList<ConfiguredFeature<?, ?>>> builder = ImmutableList.builder();

        for (int l = 0; l < i; l++) {
            int m = l;
            builder.add(list4.stream().filter(record -> record.step() == m).map(class_6543::feature).collect(ImmutableList.toImmutableList()));
        }

        this.field_34469 = builder.build();
    }

    protected abstract Codec<? extends BiomeSource> getCodec();

    public abstract BiomeSource withSeed(long seed);

    public List<Biome> getBiomes() {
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

    public abstract Biome getBiome(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler noiseSampler);

    public void addDebugInfo(List<String> info, BlockPos pos, MultiNoiseUtil.MultiNoiseSampler noiseSampler) {
    }

    public ImmutableList<ImmutableList<ConfiguredFeature<?, ?>>> method_38115() {
        return this.field_34469;
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, "fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "checkerboard", CheckerboardBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "the_end", TheEndBiomeSource.CODEC);
    }
}

