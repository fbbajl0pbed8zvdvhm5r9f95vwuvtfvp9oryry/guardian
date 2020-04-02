package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.OceanMonumentPieces;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class OceanMonumentFeature extends StructureFeature<NoneFeatureConfiguration> {
    private static final List<Biome.SpawnerData> MONUMENT_ENEMIES;

    public OceanMonumentFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
    }

    protected ChunkPos getPotentialFeatureChunkFromLocationWithOffset(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        int m = chunkGenerator.getSettings().getMonumentsSpacing();
        int n = chunkGenerator.getSettings().getMonumentsSeparation();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldgenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), s, t, 10387313);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    public boolean isFeatureChunk(BiomeManager biomeManager, ChunkGenerator<?> chunkGenerator, Random random, int i, int j, Biome biome) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkFromLocationWithOffset(chunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Set<Biome> set = chunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, chunkGenerator.getSeaLevel(), j * 16 + 9, 16);
            Iterator var9 = set.iterator();

            Biome biome2;
            do {
                if (!var9.hasNext()) {
                    Set<Biome> set2 = chunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, chunkGenerator.getSeaLevel(), j * 16 + 9, 29);
                    Iterator var13 = set2.iterator();

                    Biome biome3;
                    do {
                        if (!var13.hasNext()) {
                            return true;
                        }

                        biome3 = (Biome)var13.next();
                    } while(biome3.getBiomeCategory() == Biome.BiomeCategory.OCEAN || biome3.getBiomeCategory() == Biome.BiomeCategory.RIVER);

                    return false;
                }

                biome2 = (Biome)var9.next();
            } while(chunkGenerator.isBiomeValidStartForStructure(biome2, this));

            return false;
        } else {
            return false;
        }
    }

    public StructureFeature.StructureStartFactory getStartFactory() {
        return OceanMonumentStart::new;
    }

    public String getFeatureName() {
        return "Monument";
    }

    public int getLookupRange() {
        return 8;
    }

    public List<Biome.SpawnerData> getSpecialEnemies() {
        return MONUMENT_ENEMIES;
    }

    static {
        MONUMENT_ENEMIES = Lists.newArrayList((Object[])(new Biome.SpawnerData(EntityType.GUARDIAN, 1, 2, 4)));
    }

    public static class OceanMonumentStart extends StructureStart {
        private boolean isCreated;

        public OceanMonumentStart(StructureFeature<?> structureFeature, int i, int j, BoundingBox boundingBox, int k, long l) {
            super(structureFeature, i, j, boundingBox, k, l);
        }

        public void generatePieces(ChunkGenerator<?> chunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            this.generatePieces(i, j);
        }

        private void generatePieces(int i, int j) {
            int k = i * 16 - 29;
            int l = j * 16 - 29;
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
            this.pieces.add(new OceanMonumentPieces.MonumentBuilding(this.random, k, l, direction));
            this.calculateBoundingBox();
            this.isCreated = true;
        }

        public void postProcess(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkGenerator<?> chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos) {
            if (!this.isCreated) {
                this.pieces.clear();
                this.generatePieces(this.getChunkX(), this.getChunkZ());
            }

            super.postProcess(levelAccessor, structureFeatureManager, chunkGenerator, random, boundingBox, chunkPos);
        }
    }
}

