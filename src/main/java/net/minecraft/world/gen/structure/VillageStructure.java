package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_14859655;
import net.minecraft.unmapped.C_72373046;
import net.minecraft.unmapped.C_79766216;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class VillageStructure extends StructureFeature<C_72373046> {
    public VillageStructure(Function<Dynamic<?>, ? extends C_72373046> function) {
        super(function);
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

    @Override
    public String getName() {
        return "Village";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    public static class Start extends C_79766216 {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            C_72373046 c_72373046 = abstractChunkGenerator.m_00609418(biome, Feature.VILLAGE);
            BlockPos blockPos = new BlockPos(i * 16, 0, j * 16);
            C_14859655.m_63905590(abstractChunkGenerator, structureManager, blockPos, this.pieces, this.f_77382534, c_72373046);
            this.findBounds();
        }
    }
}

