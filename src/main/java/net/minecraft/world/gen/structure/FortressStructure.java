package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class FortressStructure extends StructureFeature<FlowerConfiguration> {
    private static final List<Biome.SpawnEntry> MONSTER_SPAWN_ENTRIES = Lists.newArrayList(
        new Biome.SpawnEntry(EntityType.BLAZE, 10, 2, 3),
        new Biome.SpawnEntry(EntityType.ZOMBIE_PIGMAN, 5, 4, 4),
        new Biome.SpawnEntry(EntityType.WITHER_SKELETON, 8, 5, 5),
        new Biome.SpawnEntry(EntityType.SKELETON, 2, 5, 5),
        new Biome.SpawnEntry(EntityType.MAGMA_CUBE, 3, 4, 4)
    );

    public FortressStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        int k = i >> 4;
        int l = j >> 4;
        random.setSeed(k ^ l << 4 ^ abstractChunkGenerator.getSeed());
        random.nextInt();
        if (random.nextInt(3) != 0) {
            return false;
        }

        if (i != (k << 4) + 4 + random.nextInt(8)) {
            return false;
        }

        if (j != (l << 4) + 4 + random.nextInt(8)) {
            return false;
        }

        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return abstractChunkGenerator.m_00739587(biome, Feature.FORTRESS);
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new FortressStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "Fortress";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return MONSTER_SPAWN_ENTRIES;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            FortressPieces.Start start = new FortressPieces.Start(worldGenRandom, (i << 4) + 2, (j << 4) + 2);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, worldGenRandom);
            List<StructurePiece> list = start.children;

            while (!list.isEmpty()) {
                int k = worldGenRandom.nextInt(list.size());
                StructurePiece structurePiece = list.remove(k);
                structurePiece.addChildren(start, this.pieces, worldGenRandom);
            }

            this.findBounds(worldAccess);
            this.moveBetweenYCoords(worldAccess, worldGenRandom, 48, 70);
        }
    }
}

