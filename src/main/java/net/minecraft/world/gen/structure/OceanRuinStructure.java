package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public class OceanRuinStructure extends TempleFeature<OceanRuinConfiguration> {
    public OceanRuinStructure(Function<Dynamic<?>, ? extends OceanRuinConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Ocean_Ruin";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    protected int getSpacing(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_0080754().m_5520565();
    }

    @Override
    protected int getSeparation(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_0080754().m_6233763();
    }

    @Override
    public StructureFeature.C_5274331 createStructure() {
        return OceanRuinStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 14357621;
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_6334195(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            OceanRuinConfiguration oceanRuinConfiguration = abstractChunkGenerator.m_0567507(biome, Feature.OCEAN_RUIN);
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k, 90, l);
            BlockRotation blockRotation = BlockRotation.values()[this.f_8962140.nextInt(BlockRotation.values().length)];
            OceanRuinPieces.addPieces(structureManager, blockPos, blockRotation, this.pieces, this.f_8962140, oceanRuinConfiguration);
            this.findBounds();
        }
    }

    public enum Type {
        WARM("warm"),
        COLD("cold");

        private static final Map<String, OceanRuinStructure.Type> f_0994565 = Arrays.stream(values())
            .collect(Collectors.toMap(OceanRuinStructure.Type::m_9026479, type -> (OceanRuinStructure.Type)type));
        private final String f_5874160;

        Type(String string) {
            this.f_5874160 = string;
        }

        public String m_9026479() {
            return this.f_5874160;
        }

        public static OceanRuinStructure.Type m_5707454(String string) {
            return f_0994565.get(string);
        }
    }
}

