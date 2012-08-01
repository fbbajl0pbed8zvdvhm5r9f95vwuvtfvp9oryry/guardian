package net.minecraft.world.gen.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.biome.Biome;

public class VillageStructure extends StructureFeature {
    public static List VALID_BIOMES = Arrays.asList(Biome.PLAINS, Biome.DESERT);
    private final int size;

    public VillageStructure(int var1) {
        this.size = var1;
    }

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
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
        Random var9 = this.world.setRandomSeed(var7, var8, 10387312);
        var7 *= var3;
        var8 *= var3;
        var7 += var9.nextInt(var3 - var4);
        var8 += var9.nextInt(var3 - var4);
        var1 = var5;
        var2 = var6;
        if (var1 == var7 && var2 == var8) {
            boolean var10 = this.world.getBiomeSource().isBiomeWithin(var1 * 16 + 8, var2 * 16 + 8, 0, VALID_BIOMES);
            if (var10) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        return new VillageStructure__Start(this.world, this.random, var1, var2, this.size);
    }
}

