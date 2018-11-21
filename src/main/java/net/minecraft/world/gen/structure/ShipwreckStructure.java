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
    public StructureFeature.C_84181435 createStructure() {
        return ShipwreckStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 165745295;
    }

    @Override
    protected int getSpacing(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_85794930().m_84865352();
    }

    @Override
    protected int getSeparation(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_85794930().m_17445735();
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            ShipwreckConfiguration shipwreckConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.SHIPWRECK);
            BlockRotation blockRotation = BlockRotation.values()[this.f_77382534.nextInt(BlockRotation.values().length)];
            BlockPos blockPos = new BlockPos(i * 16, 90, j * 16);
            ShipwreckPieces.addPieces(structureManager, blockPos, blockRotation, this.pieces, this.f_77382534, shipwreckConfiguration);
            this.findBounds();
        }
    }
}

