package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class ShipwreckStructure extends TempleFeature<ShipwreckConfiguration> {
    public ShipwreckStructure(Function<Dynamic<?>, ? extends ShipwreckConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Shipwreck";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureFeature.C_5274331 createStructure() {
        return ShipwreckStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 165745295;
    }

    @Override
    protected int getSpacing(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_0080754().m_0757597();
    }

    @Override
    protected int getSeparation(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_0080754().m_6896854();
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_6334195(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            ShipwreckConfiguration shipwreckConfiguration = abstractChunkGenerator.m_0567507(biome, Feature.SHIPWRECK);
            BlockRotation blockRotation = BlockRotation.values()[this.f_8962140.nextInt(BlockRotation.values().length)];
            BlockPos blockPos = new BlockPos(i * 16, 90, j * 16);
            ShipwreckPieces.addPieces(structureManager, blockPos, blockRotation, this.pieces, this.f_8962140, shipwreckConfiguration);
            this.findBounds();
        }
    }
}

