package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BiomeColors {
    private static final BiomeColors__ColorProvider GRASS = new BiomeColors__58979326();
    private static final BiomeColors__ColorProvider FOLIAGE = new BiomeColors__07027557();
    private static final BiomeColors__ColorProvider WATER_FOG = new BiomeColors__67187663();

    private static int getColor(WorldView var0, BlockPos var1, BiomeColors__ColorProvider var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (BlockPos__Mutable var7 : BlockPos.iterateRegionMutable(var1.add(-1, 0, -1), var1.add(1, 0, 1))) {
            int var8 = var2.getColor(var0.getBiome(var7), var7);
            var3 += (var8 & 0xFF0000) >> 16;
            var4 += (var8 & 0xFF00) >> 8;
            var5 += var8 & 0xFF;
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    public static int getGrassColor(WorldView var0, BlockPos var1) {
        return getColor(var0, var1, GRASS);
    }

    public static int getFoliageColor(WorldView var0, BlockPos var1) {
        return getColor(var0, var1, FOLIAGE);
    }

    public static int getWaterFogColor(WorldView var0, BlockPos var1) {
        return getColor(var0, var1, WATER_FOG);
    }
}

