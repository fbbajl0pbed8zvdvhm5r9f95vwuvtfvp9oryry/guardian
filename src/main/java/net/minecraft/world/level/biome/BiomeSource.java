package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public abstract class BiomeSource implements BiomeManager.NoiseBiomeSource {
    public static final Codec<BiomeSource> CODEC = Registry.BIOME_SOURCE.dispatchStable(BiomeSource::codec, Function.identity());
    protected final Map<StructureFeature<?>, Boolean> supportedStructures = Maps.newHashMap();
    protected final Set<BlockState> surfaceBlocks = Sets.newHashSet();
    protected final List<Biome> possibleBiomes;

    protected BiomeSource(Stream<Supplier<Biome>> possibleBiomes) {
        this(possibleBiomes.map(Supplier::get).collect(ImmutableList.toImmutableList()));
    }

    protected BiomeSource(List<Biome> possibleBiomes) {
        this.possibleBiomes = possibleBiomes;
    }

    protected abstract Codec<? extends BiomeSource> codec();

    public abstract BiomeSource withSeed(long seed);

    public List<Biome> possibleBiomes() {
        return this.possibleBiomes;
    }

    /**
     * @return The set of all biomes within a distance of {@code radius} blocks from the provided position.
     */
    public Set<Biome> getBiomesWithin(int x, int y, int z, int radius) {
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
                    set.add(this.getNoiseBiome(u, v, w));
                }
            }
        }

        return set;
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int x, int y, int z, int radius, Predicate<Biome> biomes, Random random) {
        return this.findBiomeHorizontal(x, y, z, radius, 1, biomes, random, false);
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int x, int y, int z, int radius, int increment, Predicate<Biome> biomes, Random random, boolean findClosest) {
        int i = QuartPos.fromBlock(x);
        int j = QuartPos.fromBlock(z);
        int k = QuartPos.fromBlock(radius);
        int l = QuartPos.fromBlock(y);
        BlockPos blockPos = null;
        int m = 0;
        int n = findClosest ? 0 : k;
        int o = n;

        while (o <= k) {
            for (int p = -o; p <= o; p += increment) {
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
                    if (biomes.test(this.getNoiseBiome(r, l, s))) {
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

    public boolean canGenerateStructure(StructureFeature<?> structure) {
        return this.supportedStructures
            .computeIfAbsent(
                structure, structureFeature -> this.possibleBiomes.stream().anyMatch(biome -> biome.getGenerationSettings().isValidStart(structureFeature))
            );
    }

    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            for (Biome biome : this.possibleBiomes) {
                this.surfaceBlocks.add(biome.getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial());
            }
        }

        return this.surfaceBlocks;
    }

    static {
        Registry.register(Registry.BIOME_SOURCE, "fixed", FixedBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "vanilla_layered", OverworldBiomeSource.CODEC);
        Registry.register(Registry.BIOME_SOURCE, "the_end", TheEndBiomeSource.CODEC);
    }
}

