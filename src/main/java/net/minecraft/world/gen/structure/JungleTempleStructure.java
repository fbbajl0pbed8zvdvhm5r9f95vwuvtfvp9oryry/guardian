package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

public class JungleTempleStructure extends TempleFeature<FlowerConfiguration> {
    public JungleTempleStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Jungle_Pyramid";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return JungleTempleStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 14357619;
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            JungleTemplePiece jungleTemplePiece = new JungleTemplePiece(this.f_77382534, i * 16, j * 16);
            this.pieces.add(jungleTemplePiece);
            this.findBounds();
        }
    }
}

