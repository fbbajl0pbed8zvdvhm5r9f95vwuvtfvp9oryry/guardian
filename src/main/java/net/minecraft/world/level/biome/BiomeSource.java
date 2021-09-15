package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.util.Graph;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public abstract class BiomeSource {
    public static final Codec<BiomeSource> CODEC;
    private final ImmutableSet<BlockState> surfaceBlocks;
    private final List<Biome> possibleBiomes;
    private final ImmutableList<ImmutableList<ConfiguredFeature<?, ?>>> featuresPerStep;

    protected BiomeSource(Stream<Supplier<Biome>> stream) {
        this((List)stream.map(Supplier::get).collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> list) {
        this.possibleBiomes = list;
        this.surfaceBlocks = (ImmutableSet)list.stream().map((biomex) -> {
            return biomex.getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial();
        }).collect(ImmutableSet.toImmutableSet());
        Map<FeatureData, Set<FeatureData>> map = Maps.newHashMap();
        int i = 0;
        Iterator var4 = list.iterator();

        ArrayList list4;
        int k;

        record FeatureData(int step, ConfiguredFeature<?, ?> feature) {
            FeatureData(int i, ConfiguredFeature<?, ?> configuredFeature) {
                this.step = i;
                this.feature = configuredFeature;
            }

            public int step() {
                return this.step;
            }

            public ConfiguredFeature<?, ?> feature() {
                return this.feature;
            }
        }

        while(var4.hasNext()) {
            Biome biome = (Biome)var4.next();
            list4 = Lists.newArrayList();
            List<List<Supplier<ConfiguredFeature<?, ?>>>> list3 = biome.getGenerationSettings().features();
            i = Math.max(i, list3.size());

            for(k = 0; k < list3.size(); ++k) {
                Iterator var9 = ((List)list3.get(k)).iterator();

                while(var9.hasNext()) {
                    Supplier<ConfiguredFeature<?, ?>> supplier = (Supplier)var9.next();
                    list4.add(new FeatureData(k, (ConfiguredFeature)supplier.get()));
                }
            }

            for(k = 0; k < list4.size(); ++k) {
                Set<FeatureData> set = (Set)map.computeIfAbsent((FeatureData)list4.get(k), (lvt0) -> {
                    return Sets.newHashSet();
                });
                if (k < list4.size() - 1) {
                    set.add((FeatureData)list4.get(k + 1));
                }
            }
        }

        Set<FeatureData> set2 = Sets.newHashSet();
        Set<FeatureData> set3 = Sets.newHashSet();
        list4 = Lists.newArrayList();
        Iterator var13 = map.keySet().iterator();

        while(var13.hasNext()) {
            FeatureData lvt8 = (FeatureData)var13.next();
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(lvt8)) {
                Objects.requireNonNull(list4);
                if (Graph.depthFirstSearch(map, set2, set3, list4::add, lvt8)) {
                    Collections.reverse(list4);
                    Stream var10002 = list4.stream();
                    Objects.requireNonNull(set3);
                    var10002 = var10002.filter(set3::contains).map(Object::toString);
                    throw new IllegalStateException("Feature order cycle found: " + (String)var10002.collect(Collectors.joining(", ")));
                }
            }
        }

        Collections.reverse(list4);
        ImmutableList.Builder<ImmutableList<ConfiguredFeature<?, ?>>> builder = ImmutableList.builder();

        for(k = 0; k < i; ++k) {
            builder.add((Object)((ImmutableList)list4.stream().filter((lvt1) -> {
                return lvt1.step() == k;
            }).map(FeatureData::feature).collect(ImmutableList.toImmutableList())));
        }

        this.featuresPerStep = builder.build();
    }

    protected abstract Codec<? extends BiomeSource> codec();

    public abstract BiomeSource withSeed(long var1);

    public List<Biome> possibleBiomes() {
        return this.possibleBiomes;
    }

    public Set<Biome> getBiomesWithin(int i, int j, int k, int l, Climate.Sampler sampler) {
        int m = QuartPos.fromBlock(i - l);
        int n = QuartPos.fromBlock(j - l);
        int o = QuartPos.fromBlock(k - l);
        int p = QuartPos.fromBlock(i + l);
        int q = QuartPos.fromBlock(j + l);
        int r = QuartPos.fromBlock(k + l);
        int s = p - m + 1;
        int t = q - n + 1;
        int u = r - o + 1;
        Set<Biome> set = Sets.newHashSet();

        for(int v = 0; v < u; ++v) {
            for(int w = 0; w < s; ++w) {
                for(int x = 0; x < t; ++x) {
                    int y = m + w;
                    int z = n + x;
                    int ab = o + v;
                    set.add(this.getNoiseBiome(y, z, ab, sampler));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int i, int j, int k, int l, Predicate<Biome> predicate, Random random, Climate.Sampler sampler) {
        return this.findBiomeHorizontal(i, j, k, l, 1, predicate, random, false, sampler);
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int i, int j, int k, int l, int m, Predicate<Biome> predicate, Random random, boolean bl, Climate.Sampler sampler) {
        int n = QuartPos.fromBlock(i);
        int o = QuartPos.fromBlock(k);
        int p = QuartPos.fromBlock(l);
        int q = QuartPos.fromBlock(j);
        BlockPos blockPos = null;
        int r = 0;
        int s = bl ? 0 : p;

        for(int t = s; t <= p; t += m) {
            for(int u = SharedConstants.debugGenerateSquareTerrainWithoutNoise ? 0 : -t; u <= t; u += m) {
                boolean bl2 = Math.abs(u) == t;

                for(int v = -t; v <= t; v += m) {
                    if (bl) {
                        boolean bl3 = Math.abs(v) == t;
                        if (!bl3 && !bl2) {
                            continue;
                        }
                    }

                    int w = n + v;
                    int x = o + u;
                    if (predicate.test(this.getNoiseBiome(w, q, x, sampler))) {
                        if (blockPos == null || random.nextInt(r + 1) == 0) {
                            blockPos = new BlockPos(QuartPos.toBlock(w), j, QuartPos.toBlock(x));
                            if (bl) {
                                return blockPos;
                            }
                        }

                        ++r;
                    }
                }
            }
        }

        return blockPos;
    }

    public abstract Biome getNoiseBiome(int var1, int var2, int var3, Climate.Sampler var4);

    public boolean hasSurfaceBlock(BlockState blockState) {
        return this.surfaceBlocks.contains(blockState);
    }

    public void addMultinoiseDebugInfo(List<String> list, BlockPos blockPos, Climate.Sampler sampler) {
    }

    public ImmutableList<ImmutableList<ConfiguredFeature<?, ?>>> featuresPerStep() {
        return this.featuresPerStep;
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, (String)"fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"the_end", TheEndBiomeSource.CODEC);
        CODEC = Registry.BIOME_SOURCE.dispatchStable(BiomeSource::codec, Function.identity());
    }
}

