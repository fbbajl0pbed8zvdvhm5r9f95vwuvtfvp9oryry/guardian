package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public abstract class BiomeSource implements BiomeManager.NoiseBiomeSource {
    public static final Codec<BiomeSource> CODEC;
    private final ImmutableSet<StructureFeature<?>> supportedStructures;
    private final ImmutableSet<BlockState> surfaceBlocks;
    private final List<Biome> possibleBiomes;
    private final ImmutableList<List<ConfiguredFeature<?, ?>>> features;

    protected BiomeSource(Stream<Supplier<Biome>> stream) {
        this((List)stream.map(Supplier::get).collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> list) {
        this.possibleBiomes = list;
        ImmutableSet.Builder<StructureFeature<?>> builder = ImmutableSet.builder();
        Iterator var3 = Registry.STRUCTURE_FEATURE.iterator();

        while(var3.hasNext()) {
            StructureFeature<?> structureFeature = (StructureFeature)var3.next();
            if (list.stream().anyMatch((biomex) -> {
                return biomex.getGenerationSettings().isValidStart(structureFeature);
            })) {
                builder.add((Object)structureFeature);
            }
        }

        this.supportedStructures = builder.build();
        ImmutableSet.Builder<BlockState> builder2 = ImmutableSet.builder();
        Iterator var16 = list.iterator();

        while(var16.hasNext()) {
            Biome biome = (Biome)var16.next();
            builder2.add((Object)biome.getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial());
        }

        this.surfaceBlocks = builder2.build();
        Map<Pair<Integer, ConfiguredFeature<?, ?>>, Set<Pair<Integer, ConfiguredFeature<?, ?>>>> map = Maps.newHashMap();
        int i = 0;
        Iterator var6 = list.iterator();

        ArrayList list5;
        int l;
        while(var6.hasNext()) {
            Biome biome2 = (Biome)var6.next();
            list5 = Lists.newArrayList();
            List<List<Supplier<ConfiguredFeature<?, ?>>>> list3 = biome2.getGenerationSettings().features();
            i = Math.max(i, list3.size());

            for(l = 0; l < list3.size(); ++l) {
                List<Supplier<ConfiguredFeature<?, ?>>> list4 = (List)list3.get(l);
                Iterator var12 = list4.iterator();

                while(var12.hasNext()) {
                    Supplier<ConfiguredFeature<?, ?>> supplier = (Supplier)var12.next();
                    ConfiguredFeature<?, ?> configuredFeature = (ConfiguredFeature)supplier.get();
                    list5.add(Pair.of(l, configuredFeature));
                }
            }

            for(l = 0; l < list5.size() - 1; ++l) {
                ((Set)map.computeIfAbsent((Pair)list5.get(l), (pairx) -> {
                    return Sets.newHashSet();
                })).add((Pair)list5.get(l + 1));
            }
        }

        Set<Pair<Integer, ConfiguredFeature<?, ?>>> set = Sets.newHashSet();
        Set<Pair<Integer, ConfiguredFeature<?, ?>>> set2 = Sets.newHashSet();
        list5 = Lists.newArrayList();
        Iterator var21 = map.keySet().iterator();

        while(var21.hasNext()) {
            Pair<Integer, ConfiguredFeature<?, ?>> pair = (Pair)var21.next();
            if (!set2.isEmpty()) {
                throw new IllegalStateException("DFS bork");
            }

            if (!set.contains(pair) && dfs(map, set, set2, list5, pair)) {
                Stream var10002 = set2.stream().map(Object::toString);
                throw new IllegalStateException("Feature order cycle found: " + (String)var10002.collect(Collectors.joining(", ")));
            }
        }

        Collections.reverse(list5);
        ImmutableList.Builder<List<ConfiguredFeature<?, ?>>> builder3 = ImmutableList.builder();

        for(l = 0; l < i; ++l) {
            builder3.add((Object)((List)list5.stream().filter((pairx) -> {
                return (Integer)pairx.getFirst() == l;
            }).map(Pair::getSecond).collect(Collectors.toList())));
        }

        this.features = builder3.build();
    }

    private static <T> boolean dfs(Map<T, Set<T>> map, Set<T> set, Set<T> set2, List<T> list, T object) {
        if (set.contains(object)) {
            return false;
        } else if (set2.contains(object)) {
            return true;
        } else {
            set2.add(object);
            Iterator var5 = ((Set)map.getOrDefault(object, ImmutableSet.of())).iterator();

            Object object2;
            do {
                if (!var5.hasNext()) {
                    set2.remove(object);
                    set.add(object);
                    list.add(object);
                    return false;
                }

                object2 = var5.next();
            } while(!dfs(map, set, set2, list, object2));

            return true;
        }
    }

    protected abstract Codec<? extends BiomeSource> codec();

    public abstract BiomeSource withSeed(long var1);

    public List<Biome> possibleBiomes() {
        return this.possibleBiomes;
    }

    public Set<Biome> getBiomesWithin(int i, int j, int k, int l) {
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
                    set.add(this.getNoiseBiome(y, z, ab));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int i, int j, int k, int l, Predicate<Biome> predicate, Random random) {
        return this.findBiomeHorizontal(i, j, k, l, 1, predicate, random, false);
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int i, int j, int k, int l, int m, Predicate<Biome> predicate, Random random, boolean bl) {
        int n = QuartPos.fromBlock(i);
        int o = QuartPos.fromBlock(k);
        int p = QuartPos.fromBlock(l);
        int q = QuartPos.fromBlock(j);
        BlockPos blockPos = null;
        int r = 0;
        int s = bl ? 0 : p;

        for(int t = s; t <= p; t += m) {
            for(int u = SharedConstants.DEBUG_GENERATE_SQUARE_TERRAIN_WITHOUT_NOISE ? 0 : -t; u <= t; u += m) {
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
                    if (predicate.test(this.getNoiseBiome(w, q, x))) {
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

    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.supportedStructures.contains(structureFeature);
    }

    public boolean hasSurfaceBlock(BlockState blockState) {
        return this.surfaceBlocks.contains(blockState);
    }

    public TerrainShape getTerrainShape(int i, int j) {
        double d = 0.03;
        double e = 342.8571468713332;
        float f = 0.0F;
        return new TerrainShape(0.03, 342.8571468713332, false, 0.0F);
    }

    public List<List<ConfiguredFeature<?, ?>>> features() {
        return this.features;
    }

    public void addMultinoiseDebugInfo(List<String> list, BlockPos blockPos) {
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, (String)"fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, (String)"the_end", TheEndBiomeSource.CODEC);
        CODEC = Registry.BIOME_SOURCE.dispatchStable(BiomeSource::codec, Function.identity());
    }

    public static class TerrainShape {
        public final double offset;
        public final double factor;
        public final boolean nearWater;
        public final float peaks;

        TerrainShape(double d, double e, boolean bl, float f) {
            this.offset = d;
            this.factor = e;
            this.nearWater = bl;
            this.peaks = f;
        }
    }
}

