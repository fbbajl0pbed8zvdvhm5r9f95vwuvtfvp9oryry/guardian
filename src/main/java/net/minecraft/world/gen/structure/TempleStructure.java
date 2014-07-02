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
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome__SpawnEntry;

public class TempleStructure extends StructureFeature {
    private static final List VALID_BIOMES = Arrays.asList(Biome.DESERT, Biome.DESERT_HILLS, Biome.JUNGLE, Biome.JUNGLE_HILLS, Biome.SWAMPLAND);
    private List spawnEntries = Lists.newArrayList();
    private int distance = 32;
    private int minDistance = 8;

    public TempleStructure() {
        this.spawnEntries.add(new Biome__SpawnEntry(WitchEntity.class, 1, 1, 1));
    }

    public TempleStructure(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.distance = MathHelper.parseInt((String)var3.getValue(), this.distance, this.minDistance + 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Temple";
    }

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        int var3 = var1;
        int var4 = var2;
        if (var1 < 0) {
            var1 -= this.distance - 1;
        }

        if (var2 < 0) {
            var2 -= this.distance - 1;
        }

        int var5 = var1 / this.distance;
        int var6 = var2 / this.distance;
        Random var7 = this.world.setRandomSeed(var5, var6, 14357617);
        var5 *= this.distance;
        var6 *= this.distance;
        var5 += var7.nextInt(this.distance - this.minDistance);
        var6 += var7.nextInt(this.distance - this.minDistance);
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            Biome var8 = this.world.getBiomeSource().getBiome(new BlockPos(var1 * 16 + 8, 0, var2 * 16 + 8));
            if (var8 == null) {
                return false;
            }

            for (Biome var10 : VALID_BIOMES) {
                if (var8 == var10) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        return new TempleStructure__Start(this.world, this.random, var1, var2);
    }

    public boolean isWitchHut(BlockPos var1) {
        StructureStart var2 = this.findStructure(var1);
        if (var2 != null && var2 instanceof TempleStructure__Start && !var2.pieces.isEmpty()) {
            StructurePiece var3 = (StructurePiece)var2.pieces.getFirst();
            return var3 instanceof TemplePieces__WitchHut;
        } else {
            return false;
        }
    }

    public List getSpawnEntries() {
        return this.spawnEntries;
    }
}

