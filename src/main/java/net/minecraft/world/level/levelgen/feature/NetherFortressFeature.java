package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.NetherBridgePieces;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class NetherFortressFeature extends StructureFeature<NoneFeatureConfiguration> {
    private static final List<Biome.SpawnerData> FORTRESS_ENEMIES;

    public NetherFortressFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
    }

    protected int getSpacing(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSpacing();
    }

    protected int getSeparation(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSeparation();
    }

    protected int getRandomSalt(ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRareNetherStructureSalt();
    }

    protected boolean isFeatureChunk(BiomeManager biomeManager, ChunkGenerator<?> chunkGenerator, WorldgenRandom worldgenRandom, int i, int j, Biome biome, ChunkPos chunkPos) {
        return worldgenRandom.nextInt(6) < 2;
    }

    public StructureFeature.StructureStartFactory getStartFactory() {
        return NetherBridgeStart::new;
    }

    public String getFeatureName() {
        return "Fortress";
    }

    public int getLookupRange() {
        return 8;
    }

    public List<Biome.SpawnerData> getSpecialEnemies() {
        return FORTRESS_ENEMIES;
    }

    static {
        FORTRESS_ENEMIES = Lists.newArrayList((Object[])(new Biome.SpawnerData(EntityType.BLAZE, 10, 2, 3), new Biome.SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 5, 4, 4), new Biome.SpawnerData(EntityType.WITHER_SKELETON, 8, 5, 5), new Biome.SpawnerData(EntityType.SKELETON, 2, 5, 5), new Biome.SpawnerData(EntityType.MAGMA_CUBE, 3, 4, 4)));
    }

    public static class NetherBridgeStart extends StructureStart {
        public NetherBridgeStart(StructureFeature<?> structureFeature, int i, int j, BoundingBox boundingBox, int k, long l) {
            super(structureFeature, i, j, boundingBox, k, l);
        }

        public void generatePieces(ChunkGenerator<?> chunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            NetherBridgePieces.StartPiece startPiece = new NetherBridgePieces.StartPiece(this.random, (i << 4) + 2, (j << 4) + 2);
            this.pieces.add(startPiece);
            startPiece.addChildren(startPiece, this.pieces, this.random);
            List<StructurePiece> list = startPiece.pendingChildren;

            while(!list.isEmpty()) {
                int k = this.random.nextInt(list.size());
                StructurePiece structurePiece = (StructurePiece)list.remove(k);
                structurePiece.addChildren(startPiece, this.pieces, this.random);
            }

            this.calculateBoundingBox();
            this.moveInsideHeights(this.random, 48, 70);
        }
    }
}

