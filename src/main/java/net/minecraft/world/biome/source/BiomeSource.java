package net.minecraft.world.biome.source;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.structure.StructureFeature;

public abstract class BiomeSource implements Tickable {
    private static final List<Biome> BIOMES_FOR_SPAWNPOINT = Lists.newArrayList(
        Biomes.FOREST, Biomes.PLAINS, Biomes.TAIGA, Biomes.TAIGA_HILLS, Biomes.FOREST_HILLS, Biomes.JUNGLE, Biomes.JUNGLE_HILLS
    );
    protected final Map<StructureFeature<?>, Boolean> allowedStructures = Maps.newHashMap();
    protected final Set<BlockState> surfaceBlocks = Sets.newHashSet();

    protected BiomeSource() {
    }

    public List<Biome> getBiomesForSpawnPoint() {
        return BIOMES_FOR_SPAWNPOINT;
    }

    @Override
    public void tick() {
    }

    @Nullable
    public Biome getBiome(BlockPos blockPos, @Nullable Biome biome) {
        return this.m_82587781(blockPos.getX(), blockPos.getZ(), biome);
    }

    @Nullable
    public abstract Biome m_82587781(int i, int j, @Nullable Biome biome);

    public Biome m_90158132(int i, int j) {
        return this.m_82587781(i << 2, j << 2, null);
    }

    public Biome[] getBiomes(int i, int j, int k, int l) {
        return this.getBiomes(i, j, k, l, true);
    }

    public abstract Biome[] getBiomes(int i, int j, int k, int l, boolean bl);

    public abstract Set<Biome> getBiomesWithin(int i, int j, int k);

    @Nullable
    public abstract BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random);

    public float getHeight(int i, int j) {
        return 0.0F;
    }

    public abstract boolean canGenerateStructure(StructureFeature<?> structureFeature);

    public abstract Set<BlockState> getSurfaceBlocks();
}

