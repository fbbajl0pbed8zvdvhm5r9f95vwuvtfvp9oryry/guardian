package net.minecraft.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.class_38;

public class VillageStructure extends StructureFeature {
    public static List BIOMES = Arrays.asList(Biome.PLAINS, Biome.DESERT);
    private final int size;

    public VillageStructure(int var1) {
        this.size = var1;
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
        byte var3 = 32;
        byte var4 = 8;
        int var5 = var1;
        int var6 = var2;
        if (var1 < 0) {
            var1 -= var3 - 1;
        }

        if (var2 < 0) {
            var2 -= var3 - 1;
        }

        int var7 = var1 / var3;
        int var8 = var2 / var3;
        Random var9 = this.world.getStructureRandom(var7, var8, 10387312);
        var7 *= var3;
        var8 *= var3;
        var7 += var9.nextInt(var3 - var4);
        var8 += var9.nextInt(var3 - var4);
        var1 = var5;
        var2 = var6;
        if (var1 == var7 && var2 == var8) {
            boolean var10 = this.world.getBiomeSource().isValid(var1 * 16 + 8, var2 * 16 + 8, 0, BIOMES);
            if (var10) {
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

