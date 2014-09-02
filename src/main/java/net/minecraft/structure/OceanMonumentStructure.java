package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.class_2260;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GeneratorConfig;

public class OceanMonumentStructure extends StructureFeature {
    private int spacing = 32;
    private int separation = 5;
    public static final List BIOMES = Arrays.asList(Biome.OCEAN, Biome.DEEP_OCEAN, Biome.RIVER, Biome.FROZEN_OCEAN, Biome.FROZEN_RIVER);
    private static final List MONSTER_SPAWNS = Lists.newArrayList();

    public OceanMonumentStructure() {
    }

    public OceanMonumentStructure(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("spacing")) {
                this.spacing = MathHelper.parseInt((String)var3.getValue(), this.spacing, 1);
            } else if (((String)var3.getKey()).equals("separation")) {
                this.separation = MathHelper.parseInt((String)var3.getValue(), this.separation, 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Monument";
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
        int var3 = var1;
        int var4 = var2;
        if (var1 < 0) {
            var1 -= this.spacing - 1;
        }

        if (var2 < 0) {
            var2 -= this.spacing - 1;
        }

        int var5 = var1 / this.spacing;
        int var6 = var2 / this.spacing;
        Random var7 = this.world.getStructureRandom(var5, var6, 10387313);
        var5 *= this.spacing;
        var6 *= this.spacing;
        var5 += (var7.nextInt(this.spacing - this.separation) + var7.nextInt(this.spacing - this.separation)) / 2;
        var6 += (var7.nextInt(this.spacing - this.separation) + var7.nextInt(this.spacing - this.separation)) / 2;
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            if (this.world.getBiomeSource().getBiomeAt(new BlockPos(var1 * 16 + 8, 64, var2 * 16 + 8), null) != Biome.DEEP_OCEAN) {
                return false;
            }

            boolean var8 = this.world.getBiomeSource().isValid(var1 * 16 + 8, var2 * 16 + 8, 29, BIOMES);
            if (var8) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        return new class_2260(this.world, this.random, var1, var2);
    }

    public List getSpawnableMobs() {
        return MONSTER_SPAWNS;
    }

    static {
        MONSTER_SPAWNS.add(new SpawnEntry(GuardianEntity.class, 1, 2, 4));
    }
}

