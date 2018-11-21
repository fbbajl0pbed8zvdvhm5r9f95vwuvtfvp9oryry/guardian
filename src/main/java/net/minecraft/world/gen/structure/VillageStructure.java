package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class VillageStructure extends StructureFeature<VillageConfiguration> {
    private static final List<Biome.SpawnEntry> f_31038527 = Lists.newArrayList(new Biome.SpawnEntry(EntityType.CAT, 1, 1, 5));

    public VillageStructure(Function<Dynamic<?>, ? extends VillageConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Village";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Override
    public List<Biome.SpawnEntry> m_87927497() {
        return f_31038527;
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = abstractChunkGenerator.m_85794930().m_07129765();
        int n = abstractChunkGenerator.m_85794930().m_57222688();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, 10387312);
        s *= m;
        t *= m;
        s += random.nextInt(m - n);
        t += random.nextInt(m - n);
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
            return abstractChunkGenerator.m_00739587(biome, Feature.VILLAGE);
        } else {
            return false;
        }
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return VillageStructure.Start::new;
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            VillageConfiguration villageConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.VILLAGE);
            List<VillagePieces.VillagePieceWeight> list = VillagePieces.getPieceWeights(this.f_77382534, villageConfiguration.size);
            VillagePieces.Start start = new VillagePieces.Start(this.f_77382534, (i << 4) + 2, (j << 4) + 2, list, villageConfiguration);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, this.f_77382534);
            List<StructurePiece> list2 = start.roadPieces;
            List<StructurePiece> list3 = start.buildingPieces;

            while (!list2.isEmpty() || !list3.isEmpty()) {
                if (list2.isEmpty()) {
                    int k = this.f_77382534.nextInt(list3.size());
                    StructurePiece structurePiece = list3.remove(k);
                    structurePiece.addChildren(start, this.pieces, this.f_77382534);
                } else {
                    int l = this.f_77382534.nextInt(list2.size());
                    StructurePiece structurePiece2 = list2.remove(l);
                    structurePiece2.addChildren(start, this.pieces, this.f_77382534);
                }
            }

            this.findBounds();
            int m = 0;

            for (StructurePiece structurePiece3 : this.pieces) {
                if (!(structurePiece3 instanceof VillagePieces.Road)) {
                    m++;
                }
            }

            if (m <= 2) {
                this.pieces.clear();
            }
        }
    }
}

