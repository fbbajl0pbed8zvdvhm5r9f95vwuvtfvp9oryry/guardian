package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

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
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), null);
        return new ShipwreckStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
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
        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            ShipwreckConfiguration shipwreckConfiguration = abstractChunkGenerator.m_00609418(biome, Feature.SHIPWRECK);
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            BlockPos blockPos = new BlockPos(i * 16, 90, j * 16);
            ShipwreckPieces.addPieces(
                worldAccess.getStorage().getStructureManager(), blockPos, blockRotation, this.pieces, worldGenRandom, shipwreckConfiguration
            );
            this.findBounds(worldAccess);
        }
    }
}

