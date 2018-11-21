package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

public class IglooStructure extends TempleFeature<FlowerConfiguration> {
    public IglooStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Igloo";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return IglooStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 14357618;
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            FlowerConfiguration flowerConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.IGLOO);
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k, 90, l);
            BlockRotation blockRotation = BlockRotation.values()[this.f_77382534.nextInt(BlockRotation.values().length)];
            IglooPiece.add(structureManager, blockPos, blockRotation, this.pieces, this.f_77382534, flowerConfiguration);
            this.findBounds();
        }
    }
}

