package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class BiomeColors {
    private static final BiomeColors.ColorProvider GRASS = new BiomeColors.ColorProvider() {
        @Override
        public int getColor(Biome biome, BlockPos blockPos) {
            return biome.getGrassColor(blockPos);
        }
    };
    private static final BiomeColors.ColorProvider FOLIAGE = new BiomeColors.ColorProvider() {
        @Override
        public int getColor(Biome biome, BlockPos blockPos) {
            return biome.getFoliageColor(blockPos);
        }
    };
    private static final BiomeColors.ColorProvider WATER = new BiomeColors.ColorProvider() {
        @Override
        public int getColor(Biome biome, BlockPos blockPos) {
            return biome.getWaterColor();
        }
    };
    private static final BiomeColors.ColorProvider WATER_FOG = new BiomeColors.ColorProvider() {
        @Override
        public int getColor(Biome biome, BlockPos blockPos) {
            return biome.getWaterFogColor();
        }
    };

    private static int getColor(BlockLightView blockLightView, BlockPos blockPos, BiomeColors.ColorProvider colorProvider) {
        int i = 0;
        int j = 0;
        int k = 0;
        int l = Minecraft.getInstance().options.biomeBlendRadius;
        int m = (l * 2 + 1) * (l * 2 + 1);

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-l, 0, -l), blockPos.add(l, 0, l))) {
            int n = colorProvider.getColor(blockLightView.getBiome(mutable), mutable);
            i += (n & 0xFF0000) >> 16;
            j += (n & 0xFF00) >> 8;
            k += n & 0xFF;
        }

        return (i / m & 0xFF) << 16 | (j / m & 0xFF) << 8 | k / m & 0xFF;
    }

    public static int getGrassColor(BlockLightView blockLightView, BlockPos blockPos) {
        return getColor(blockLightView, blockPos, GRASS);
    }

    public static int getFoliageColor(BlockLightView blockLightView, BlockPos blockPos) {
        return getColor(blockLightView, blockPos, FOLIAGE);
    }

    public static int getWaterColor(BlockLightView blockLightView, BlockPos blockPos) {
        return getColor(blockLightView, blockPos, WATER);
    }

    @Environment(EnvType.CLIENT)
    interface ColorProvider {
        int getColor(Biome biome, BlockPos blockPos);
    }
}

