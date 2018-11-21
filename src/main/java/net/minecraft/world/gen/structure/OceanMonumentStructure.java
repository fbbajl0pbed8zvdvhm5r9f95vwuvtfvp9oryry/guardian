package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

public class OceanMonumentStructure extends StructureFeature<FlowerConfiguration> {
    private static final List<Biome.SpawnEntry> SPAWN_ENTRIES = Lists.newArrayList(new Biome.SpawnEntry(EntityType.GUARDIAN, 1, 2, 4));

    public OceanMonumentStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = abstractChunkGenerator.m_85794930().m_61499269();
        int n = abstractChunkGenerator.m_85794930().m_76352559();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, 10387313);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            for (Biome biome : abstractChunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 16)) {
                if (!abstractChunkGenerator.m_00739587(biome, Feature.OCEAN_MONUMENT)) {
                    return false;
                }
            }

            for (Biome biome2 : abstractChunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 29)) {
                if (biome2.getBiomeCategory() != Biome.BiomeCategory.OCEAN && biome2.getBiomeCategory() != Biome.BiomeCategory.RIVER) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return OceanMonumentStructure.Start::new;
    }

    @Override
    public String getName() {
        return "Monument";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return SPAWN_ENTRIES;
    }

    public static class Start extends StructureStart {
        private boolean initialized;

        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            this.m_93151461(i, j);
        }

        private void m_93151461(int i, int j) {
            int k = i * 16 - 29;
            int l = j * 16 - 29;
            Direction direction = Direction.Plane.HORIZONTAL.pick(this.f_77382534);
            this.pieces.add(new OceanMonumentPieces.OceanMonument(this.f_77382534, k, l, direction));
            this.findBounds();
            this.initialized = true;
        }

        @Override
        public void postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (!this.initialized) {
                this.pieces.clear();
                this.m_93151461(this.getChunkX(), this.getChunkZ());
            }

            super.postProcess(worldAccess, random, structureBox, chunkPos);
        }
    }
}

