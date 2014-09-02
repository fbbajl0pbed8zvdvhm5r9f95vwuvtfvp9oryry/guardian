package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.class_3;

public class TempleStructure extends StructureFeature {
    private static final List BIOMES = Arrays.asList(Biome.DESERT, Biome.DESERT_HILLS, Biome.JUNGLE, Biome.JUNGLE_HILLS, Biome.SWAMPLAND);
    private List monsterSpawns = Lists.newArrayList();
    private int distance = 32;
    private int field_4960 = 8;

    public TempleStructure() {
        this.monsterSpawns.add(new SpawnEntry(WitchEntity.class, 1, 1, 1));
    }

    public TempleStructure(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.distance = MathHelper.parseInt((String)var3.getValue(), this.distance, this.field_4960 + 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Temple";
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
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
        Random var7 = this.world.getStructureRandom(var5, var6, 14357617);
        var5 *= this.distance;
        var6 *= this.distance;
        var5 += var7.nextInt(this.distance - this.field_4960);
        var6 += var7.nextInt(this.distance - this.field_4960);
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            Biome var8 = this.world.getBiomeSource().getBiomeAt(new BlockPos(var1 * 16 + 8, 0, var2 * 16 + 8));
            if (var8 == null) {
                return false;
            }

            for (Biome var10 : BIOMES) {
                if (var8 == var10) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        return new class_3(this.world, this.random, var1, var2);
    }

    public boolean isSwampHut(BlockPos var1) {
        GeneratorConfig var2 = this.getGeneratorConfigAtPos(var1);
        if (var2 != null && var2 instanceof class_3 && !var2.children.isEmpty()) {
            StructurePiece var3 = (StructurePiece)var2.children.getFirst();
            return var3 instanceof class_1284;
        } else {
            return false;
        }
    }

    public List getMonsterSpawns() {
        return this.monsterSpawns;
    }
}

