package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class TempleStructure extends StructureFeature {
    private static final List<Biome> VALID_BIOMES = Arrays.asList(
        Biomes.DESERT, Biomes.DESERT_HILLS, Biomes.JUNGLE, Biomes.JUNGLE_HILLS, Biomes.SWAMPLAND, Biomes.ICE_FLATS, Biomes.TAIGA_COLD
    );
    private final List<Biome.SpawnEntry> spawnEntries = Lists.newArrayList();
    private int distance = 32;
    private final int minDistance = 8;

    public TempleStructure() {
        this.spawnEntries.add(new Biome.SpawnEntry(WitchEntity.class, 1, 1, 1));
    }

    public TempleStructure(Map<String, String> map) {
        this();

        for (Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("distance")) {
                this.distance = MathHelper.parseInt(entry.getValue(), this.distance, 9);
            }
        }
    }

    @Override
    public String getName() {
        return "Temple";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i;
        int l = j;
        if (i < 0) {
            i -= this.distance - 1;
        }

        if (j < 0) {
            j -= this.distance - 1;
        }

        int m = i / this.distance;
        int n = j / this.distance;
        Random random = this.world.setRandomSeed(m, n, 14357617);
        m *= this.distance;
        n *= this.distance;
        m += random.nextInt(this.distance - 8);
        n += random.nextInt(this.distance - 8);
        i = k;
        j = l;
        if (i == m && j == n) {
            Biome biome = this.world.getBiomeSource().getBiome(new BlockPos(i * 16 + 8, 0, j * 16 + 8));
            if (biome == null) {
                return false;
            }

            for (Biome biome2 : VALID_BIOMES) {
                if (biome == biome2) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        this.world = world;
        return findNearestPosition(world, this, blockPos, this.distance, 8, 14357617, false, 100, bl);
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new TempleStructure.Start(this.world, this.random, i, j);
    }

    public boolean isWitchHut(BlockPos blockPos) {
        StructureStart structureStart = this.findStructure(blockPos);
        if (structureStart != null && structureStart instanceof TempleStructure.Start && !structureStart.pieces.isEmpty()) {
            StructurePiece structurePiece = structureStart.pieces.get(0);
            return structurePiece instanceof TemplePieces.WitchHut;
        } else {
            return false;
        }
    }

    public List<Biome.SpawnEntry> getSpawnEntries() {
        return this.spawnEntries;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int i, int j) {
            this(world, random, i, j, world.getBiome(new BlockPos(i * 16 + 8, 0, j * 16 + 8)));
        }

        public Start(World world, Random random, int i, int j, Biome biome) {
            super(i, j);
            if (biome == Biomes.JUNGLE || biome == Biomes.JUNGLE_HILLS) {
                TemplePieces.JungleTemple jungleTemple = new TemplePieces.JungleTemple(random, i * 16, j * 16);
                this.pieces.add(jungleTemple);
            } else if (biome == Biomes.SWAMPLAND) {
                TemplePieces.WitchHut witchHut = new TemplePieces.WitchHut(random, i * 16, j * 16);
                this.pieces.add(witchHut);
            } else if (biome == Biomes.DESERT || biome == Biomes.DESERT_HILLS) {
                TemplePieces.DesertPyramid desertPyramid = new TemplePieces.DesertPyramid(random, i * 16, j * 16);
                this.pieces.add(desertPyramid);
            } else if (biome == Biomes.ICE_FLATS || biome == Biomes.TAIGA_COLD) {
                TemplePieces.Igloo igloo = new TemplePieces.Igloo(random, i * 16, j * 16);
                this.pieces.add(igloo);
            }

            this.findBounds();
        }
    }
}

