package net.minecraft.world.biome.source;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.class_6496;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.gen.feature.ConfiguredFeature;

public abstract class BiomeSource {
    public static final Codec<BiomeSource> CODEC = Registry.BIOME_SOURCE.dispatchStable(BiomeSource::getCodec, Function.identity());
    private final ImmutableSet<BlockState> topMaterials;
    private final List<Biome> biomes;
    private final ImmutableList<ImmutableList<ConfiguredFeature<?, ?>>> field_34469;

    protected BiomeSource(Stream<Supplier<Biome>> stream) {
        this(stream.map(Supplier::get).collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> list) {
        this.biomes = list;

        record class_6543(int comp_68, ConfiguredFeature<?, ?> comp_69) {
        }

        this.topMaterials = list.stream()
            .map(biome -> biome.getGenerationSettings().getSurfaceConfig().getTopMaterial())
            .collect(ImmutableSet.toImmutableSet());
        Map<class_6543, Set<class_6543>> map = Maps.newHashMap();
        int i = 0;

        for (Biome biome : list) {
            List<class_6543> list2 = Lists.newArrayList();
            List<List<Supplier<ConfiguredFeature<?, ?>>>> list3 = biome.getGenerationSettings().getFeatures();
            i = Math.max(i, list3.size());

            for (int j = 0; j < list3.size(); j++) {
                for (Supplier<ConfiguredFeature<?, ?>> supplier : list3.get(j)) {
                    list2.add(new class_6543(j, supplier.get()));
                }
            }

            for (int k = 0; k < list2.size(); k++) {
                Set<class_6543> set = map.computeIfAbsent(list2.get(k), record -> Sets.newHashSet());
                if (k < list2.size() - 1) {
                    set.add(list2.get(k + 1));
                }
            }
        }

        Set<class_6543> set2 = Sets.newHashSet();
        Set<class_6543> set3 = Sets.newHashSet();
        List<class_6543> list4 = Lists.newArrayList();

        for (class_6543 record : map.keySet()) {
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(record) && class_6496.method_37951(map, set2, set3, list4::add, record)) {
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
            builder.add(list4.stream().filter(record -> record.comp_68() == m).map(class_6543::comp_69).collect(ImmutableList.toImmutableList()));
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
                    set.add(this.method_38109(u, v, w, multiNoiseSampler));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos locateBiome(int x, int y, int z, int radius, Predicate<Biome> predicate, Random random, MultiNoiseUtil.MultiNoiseSampler multiNoiseSampler) {
        return this.locateBiome(x, y, z, radius, 1, predicate, random, false, multiNoiseSampler);
    }

    @Nullable
    public BlockPos locateBiome(
        int x, int y, int z, int radius, int i, Predicate<Biome> predicate, Random random, boolean bl, MultiNoiseUtil.MultiNoiseSampler multiNoiseSampler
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
                    if (predicate.test(this.method_38109(s, m, t, multiNoiseSampler))) {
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

    public abstract Biome method_38109(int i, int j, int k, MultiNoiseUtil.MultiNoiseSampler multiNoiseSampler);

    public boolean method_38113(BlockState blockState) {
        return this.topMaterials.contains(blockState);
    }

    public void addDebugInfo(List<String> info, BlockPos pos, MultiNoiseUtil.MultiNoiseSampler multiNoiseSampler) {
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

