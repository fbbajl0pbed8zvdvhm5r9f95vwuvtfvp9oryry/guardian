package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class WithHutStructure extends TempleFeature<FlowerConfiguration> {
    private static final List<Biome.SpawnEntry> SPAWN_ENTRIES = Lists.newArrayList(new Biome.SpawnEntry(EntityType.WITCH, 1, 1, 1));
    private static final List<Biome.SpawnEntry> f_7953699 = Lists.newArrayList(new Biome.SpawnEntry(EntityType.f_1035284, 1, 1, 1));

    public WithHutStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Swamp_Hut";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.PLAINS);
        return new WithHutStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    protected int getRandomSalt() {
        return 14357620;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return SPAWN_ENTRIES;
    }

    @Override
    public List<Biome.SpawnEntry> m_9055656() {
        return f_7953699;
    }

    public boolean isWitchHut(WorldAccess worldAccess, BlockPos blockPos) {
        StructureStart structureStart = this.findStructure(worldAccess, blockPos, true);
        if (structureStart != INVALID && structureStart instanceof WithHutStructure.Start && !structureStart.getPieces().isEmpty()) {
            StructurePiece structurePiece = structureStart.getPieces().get(0);
            return structurePiece instanceof SwapHutPiece;
        } else {
            return false;
        }
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            SwapHutPiece swapHutPiece = new SwapHutPiece(worldGenRandom, i * 16, j * 16);
            this.pieces.add(swapHutPiece);
            this.findBounds(worldAccess);
        }
    }
}

