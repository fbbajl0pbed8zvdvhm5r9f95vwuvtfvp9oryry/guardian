package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_29814673;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class BuriedTreasureStructure extends StructureFeature<BuriedTreasureConfiguration> {
    public BuriedTreasureStructure(Function<Dynamic<?>, ? extends BuriedTreasureConfiguration> function) {
        super(function);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
        if (abstractChunkGenerator.m_00739587(biome, Feature.BURIED_TREASURE)) {
            ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), i, j, 10387320);
            BuriedTreasureConfiguration buriedTreasureConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.BURIED_TREASURE);
            return random.nextFloat() < buriedTreasureConfiguration.probability;
        } else {
            return false;
        }
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return BuriedTreasureStructure.Start::new;
    }

    @Override
    public String getName() {
        return "Buried_Treasure";
    }

    @Override
    public int getLookupRange() {
        return 1;
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k + 9, 90, l + 9);
            this.pieces.add(new C_29814673.C_80458775(blockPos));
            this.findBounds();
        }

        @Override
        public BlockPos getLocatePos() {
            return new BlockPos((this.getChunkX() << 4) + 9, 0, (this.getChunkZ() << 4) + 9);
        }
    }
}

