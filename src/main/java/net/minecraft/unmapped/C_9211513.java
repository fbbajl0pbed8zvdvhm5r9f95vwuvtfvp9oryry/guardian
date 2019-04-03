package net.minecraft.unmapped;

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
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.TempleFeature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class C_9211513 extends TempleFeature<C_8814697> {
    private static final List<Biome.SpawnEntry> f_7426564 = Lists.newArrayList(new Biome.SpawnEntry(EntityType.f_8352723, 1, 1, 1));

    public C_9211513(Function<Dynamic<?>, ? extends C_8814697> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Pillager_Outpost";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return f_7426564;
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            int k = i >> 4;
            int l = j >> 4;
            random.setSeed(k ^ l << 4 ^ abstractChunkGenerator.getSeed());
            random.nextInt();
            if (random.nextInt(5) != 0) {
                return false;
            }

            Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
            if (abstractChunkGenerator.m_6816261(biome, Feature.f_1389645)) {
                for (int m = i - 10; m <= i + 10; m++) {
                    for (int n = j - 10; n <= j + 10; n++) {
                        if (Feature.VILLAGE.isFeatureChunk(abstractChunkGenerator, random, m, n)) {
                            return false;
                        }
                    }
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public StructureFeature.C_5274331 createStructure() {
        return C_9211513.C_9894615::new;
    }

    @Override
    protected int getRandomSalt() {
        return 165745296;
    }

    public static class C_9894615 extends C_9998037 {
        public C_9894615(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_6334195(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            BlockPos blockPos = new BlockPos(i * 16, 90, j * 16);
            C_6097556.m_5905981(abstractChunkGenerator, structureManager, blockPos, this.pieces, this.f_8962140);
            this.findBounds();
        }
    }
}

