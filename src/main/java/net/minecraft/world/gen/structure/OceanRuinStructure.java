package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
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
        return abstractChunkGenerator.m_85794930().m_51504486();
    }

    @Override
    protected int getSeparation(AbstractChunkGenerator<?> abstractChunkGenerator) {
        return abstractChunkGenerator.m_85794930().m_49282823();
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        return new OceanRuinStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357621;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            OceanRuinConfiguration oceanRuinConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.OCEAN_RUIN);
            int k = i * 16;
            int l = j * 16;
            BlockPos blockPos = new BlockPos(k, 90, l);
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            StructureManager structureManager = worldAccess.getStorage().getStructureManager();
            OceanRuinPieces.addPieces(structureManager, blockPos, blockRotation, this.pieces, worldGenRandom, oceanRuinConfiguration);
            this.findBounds(worldAccess);
        }
    }

    public enum Type {
        WARM("warm"),
        COLD("cold");

        private static final Map<String, OceanRuinStructure.Type> f_68276305 = Arrays.stream(values())
            .collect(Collectors.toMap(OceanRuinStructure.Type::m_17212088, type -> (OceanRuinStructure.Type)type));
        private final String f_80298815;

        Type(String string) {
            this.f_80298815 = string;
        }

        public String m_17212088() {
            return this.f_80298815;
        }

        public static OceanRuinStructure.Type m_89899097(String string) {
            return f_68276305.get(string);
        }
    }
}

