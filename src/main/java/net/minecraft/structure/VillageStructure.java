package net.minecraft.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.class_38;

public class VillageStructure extends StructureFeature {
    public static final List BIOMES = Arrays.asList(Biome.PLAINS, Biome.DESERT, Biome.SAVANNA);
    private int size;
    private int distance = 32;
    private int field_4973 = 8;

    public VillageStructure() {
    }

    public VillageStructure(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("size")) {
                this.size = MathHelper.parseInt((String)var3.getValue(), this.size, 0);
            } else if (((String)var3.getKey()).equals("distance")) {
                this.distance = MathHelper.parseInt((String)var3.getValue(), this.distance, this.field_4973 + 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Village";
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
        Random var7 = this.world.getStructureRandom(var5, var6, 10387312);
        var5 *= this.distance;
        var6 *= this.distance;
        var5 += var7.nextInt(this.distance - this.field_4973);
        var6 += var7.nextInt(this.distance - this.field_4973);
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            boolean var8 = this.world.getBiomeSource().isValid(var1 * 16 + 8, var2 * 16 + 8, 0, BIOMES);
            if (var8) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        return new class_38(this.world, this.random, var1, var2, this.size);
    }
}

