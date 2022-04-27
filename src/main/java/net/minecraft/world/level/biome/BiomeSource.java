package net.minecraft.world.level.biome;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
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
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.util.Graph;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public abstract class BiomeSource implements BiomeResolver {
    public static final Codec<BiomeSource> CODEC;
    private final Set<Holder<Biome>> possibleBiomes;
    private final Supplier<List<StepFeatureData>> featuresPerStep;

    protected BiomeSource(Stream<Holder<Biome>> stream) {
        this(stream.distinct().toList());
    }

    protected BiomeSource(List<Holder<Biome>> list) {
        this.possibleBiomes = new ObjectLinkedOpenHashSet(list);
        this.featuresPerStep = Suppliers.memoize(() -> {
            return this.buildFeaturesPerStep(list, true);
        });
    }

    private List<StepFeatureData> buildFeaturesPerStep(List<Holder<Biome>> list, boolean bl) {
        Object2IntMap<PlacedFeature> object2IntMap = new Object2IntOpenHashMap();
        MutableInt mutableInt = new MutableInt(0);
        Comparator<FeatureData> comparator = Comparator.comparingInt(FeatureData::step).thenComparingInt(FeatureData::featureIndex);
        Map<FeatureData, Set<FeatureData>> map = new TreeMap(comparator);
        int i = 0;
        Iterator var8 = list.iterator();

        record FeatureData(int featureIndex, int step, PlacedFeature feature) {
            FeatureData(int i, int j, PlacedFeature placedFeature) {
                this.featureIndex = i;
                this.step = j;
                this.feature = placedFeature;
            }

            public int featureIndex() {
                return this.featureIndex;
            }

            public int step() {
                return this.step;
            }

            public PlacedFeature feature() {
                return this.feature;
            }
        }

        while(var8.hasNext()) {
            Holder<Biome> holder = (Holder)var8.next();
            Biome biome = (Biome)holder.value();
            List<FeatureData> list2 = Lists.newArrayList();
            List<HolderSet<PlacedFeature>> list3 = biome.getGenerationSettings().features();
            i = Math.max(i, list3.size());

            int k;
            for(k = 0; k < list3.size(); ++k) {
                Iterator var14 = ((HolderSet)list3.get(k)).iterator();

                while(var14.hasNext()) {
                    Holder<PlacedFeature> holder2 = (Holder)var14.next();
                    PlacedFeature placedFeature = (PlacedFeature)holder2.value();
                    list2.add(new FeatureData(object2IntMap.computeIfAbsent(placedFeature, (Object2IntFunction)((object) -> {
                        return mutableInt.getAndIncrement();
                    })), k, placedFeature));
                }
            }

            for(k = 0; k < list2.size(); ++k) {
                Set<FeatureData> set = (Set)map.computeIfAbsent((FeatureData)list2.get(k), (lvt1) -> {
                    return new TreeSet(comparator);
                });
                if (k < list2.size() - 1) {
                    set.add((FeatureData)list2.get(k + 1));
                }
            }
        }

        Set<FeatureData> set2 = new TreeSet(comparator);
        Set<FeatureData> set3 = new TreeSet(comparator);
        List<FeatureData> list4 = Lists.newArrayList();
        Iterator var22 = map.keySet().iterator();

        while(var22.hasNext()) {
            FeatureData lvt12 = (FeatureData)var22.next();
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(lvt12)) {
                Objects.requireNonNull(list4);
                if (Graph.depthFirstSearch(map, set2, set3, list4::add, lvt12)) {
                    if (!bl) {
                        throw new IllegalStateException("Feature order cycle found");
                    }

                    List<Holder<Biome>> list5 = new ArrayList(list);

                    int l;
                    do {
                        l = list5.size();
                        ListIterator<Holder<Biome>> listIterator = list5.listIterator();

                        while(listIterator.hasNext()) {
                            Holder<Biome> holder3 = (Holder)listIterator.next();
                            listIterator.remove();

                            try {
                                this.buildFeaturesPerStep(list5, false);
                            } catch (IllegalStateException var18) {
                                continue;
                            }

                            listIterator.add(holder3);
                        }
                    } while(l != list5.size());

                    throw new IllegalStateException("Feature order cycle found, involved biomes: " + list5);
                }
            }
        }

        Collections.reverse(list4);
        ImmutableList.Builder<StepFeatureData> builder = ImmutableList.builder();

        for(int m = 0; m < i; ++m) {
            List<PlacedFeature> list6 = (List)list4.stream().filter((lvt1) -> {
                return lvt1.step() == m;
            }).map(FeatureData::feature).collect(Collectors.toList());
            int o = list6.size();
            Object2IntMap<PlacedFeature> object2IntMap2 = new Object2IntOpenCustomHashMap(o, Util.identityStrategy());

            for(int p = 0; p < o; ++p) {
                object2IntMap2.put((PlacedFeature)list6.get(p), p);
            }

            builder.add((Object)(new StepFeatureData(list6, object2IntMap2)));
        }

        return builder.build();
    }

    protected abstract Codec<? extends BiomeSource> codec();

    public Set<Holder<Biome>> possibleBiomes() {
        return this.possibleBiomes;
    }

    public Set<Holder<Biome>> getBiomesWithin(int i, int j, int k, int l, Climate.Sampler sampler) {
        int m = QuartPos.fromBlock(i - l);
        int n = QuartPos.fromBlock(j - l);
        int o = QuartPos.fromBlock(k - l);
        int p = QuartPos.fromBlock(i + l);
        int q = QuartPos.fromBlock(j + l);
        int r = QuartPos.fromBlock(k + l);
        int s = p - m + 1;
        int t = q - n + 1;
        int u = r - o + 1;
        Set<Holder<Biome>> set = Sets.newHashSet();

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
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(int i, int j, int k, int l, Predicate<Holder<Biome>> predicate, RandomSource randomSource, Climate.Sampler sampler) {
        return this.findBiomeHorizontal(i, j, k, l, 1, predicate, randomSource, false, sampler);
    }

    @Nullable
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(BlockPos blockPos, int i, int j, int k, Predicate<Holder<Biome>> predicate, Climate.Sampler sampler, LevelReader levelReader) {
        Set<Holder<Biome>> set = (Set)this.possibleBiomes().stream().filter(predicate).collect(Collectors.toUnmodifiableSet());
        if (set.isEmpty()) {
            return null;
        } else {
            int l = Math.floorDiv(i, j);
            int[] is = Mth.outFromOrigin(blockPos.getY(), levelReader.getMinBuildHeight() + 1, levelReader.getMaxBuildHeight(), k).toArray();
            Iterator var11 = BlockPos.spiralAround(BlockPos.ZERO, l, Direction.EAST, Direction.SOUTH).iterator();

            while(var11.hasNext()) {
                BlockPos.MutableBlockPos mutableBlockPos = (BlockPos.MutableBlockPos)var11.next();
                int m = blockPos.getX() + mutableBlockPos.getX() * j;
                int n = blockPos.getZ() + mutableBlockPos.getZ() * j;
                int o = QuartPos.fromBlock(m);
                int p = QuartPos.fromBlock(n);
                int[] var17 = is;
                int var18 = is.length;

                for(int var19 = 0; var19 < var18; ++var19) {
                    int q = var17[var19];
                    int r = QuartPos.fromBlock(q);
                    Holder<Biome> holder = this.getNoiseBiome(o, r, p, sampler);
                    if (set.contains(holder)) {
                        return Pair.of(new BlockPos(m, q, n), holder);
                    }
                }
            }

            return null;
        }
    }

    @Nullable
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(int i, int j, int k, int l, int m, Predicate<Holder<Biome>> predicate, RandomSource randomSource, boolean bl, Climate.Sampler sampler) {
        int n = QuartPos.fromBlock(i);
        int o = QuartPos.fromBlock(k);
        int p = QuartPos.fromBlock(l);
        int q = QuartPos.fromBlock(j);
        Pair<BlockPos, Holder<Biome>> pair = null;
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
                    Holder<Biome> holder = this.getNoiseBiome(w, q, x, sampler);
                    if (predicate.test(holder)) {
                        if (pair == null || randomSource.nextInt(r + 1) == 0) {
                            BlockPos blockPos = new BlockPos(QuartPos.toBlock(w), j, QuartPos.toBlock(x));
                            if (bl) {
                                return Pair.of(blockPos, holder);
                            }

                            pair = Pair.of(blockPos, holder);
                        }

                        ++r;
                    }
                }
            }
        }

        return pair;
    }

    public abstract Holder<Biome> getNoiseBiome(int var1, int var2, int var3, Climate.Sampler var4);

    public void addDebugInfo(List<String> list, BlockPos blockPos, Climate.Sampler sampler) {
    }

    public List<StepFeatureData> featuresPerStep() {
        return (List)this.featuresPerStep.get();
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, (String)"fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"the_end", TheEndBiomeSource.CODEC);
        CODEC = Registry.BIOME_SOURCE.byNameCodec().dispatchStable(BiomeSource::codec, Function.identity());
    }

    public static record StepFeatureData(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
        public StepFeatureData(List<PlacedFeature> list, ToIntFunction<PlacedFeature> toIntFunction) {
            this.features = list;
            this.indexMapping = toIntFunction;
        }

        public List<PlacedFeature> features() {
            return this.features;
        }

        public ToIntFunction<PlacedFeature> indexMapping() {
            return this.indexMapping;
        }
    }
}

