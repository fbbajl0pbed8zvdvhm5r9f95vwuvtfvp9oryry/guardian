package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29205863;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class BiomeColors {
    private static final BiomeColors.ColorProvider GRASS = Biome::getGrassColor;
    private static final BiomeColors.ColorProvider FOLIAGE = Biome::getFoliageColor;
    private static final BiomeColors.ColorProvider WATER = (biome, blockPos) -> biome.getWaterColor();
    private static final BiomeColors.ColorProvider WATER_FOG = (biome, blockPos) -> biome.getWaterFogColor();

    private static int getColor(BlockBiomeView blockBiomeView, BlockPos blockPos, BiomeColors.ColorProvider colorProvider) {
        int i = 0;
        int j = 0;
        int k = 0;
        int l = Minecraft.getInstance().options.biomeBlendRadius;
        if (l == 0) {
            return colorProvider.getColor(blockBiomeView.getBiome(blockPos), blockPos);
        }

        int m = (l * 2 + 1) * (l * 2 + 1);
        C_29205863 c_29205863 = new C_29205863(
            blockPos.getX() - l, blockPos.getY(), blockPos.getZ() - l, blockPos.getX() + l, blockPos.getY(), blockPos.getZ() + l
        );
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        while (c_29205863.m_97468855()) {
            mutable.set(c_29205863.m_72083341(), c_29205863.m_20020161(), c_29205863.m_44636086());
            int n = colorProvider.getColor(blockBiomeView.getBiome(mutable), mutable);
            i += (n & 0xFF0000) >> 16;
            j += (n & 0xFF00) >> 8;
            k += n & 0xFF;
        }

        return (i / m & 0xFF) << 16 | (j / m & 0xFF) << 8 | k / m & 0xFF;
    }

    public static int getGrassColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return getColor(blockBiomeView, blockPos, GRASS);
    }

    public static int getFoliageColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return getColor(blockBiomeView, blockPos, FOLIAGE);
    }

    public static int getWaterColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return getColor(blockBiomeView, blockPos, WATER);
    }

    @Environment(EnvType.CLIENT)
    interface ColorProvider {
        int getColor(Biome biome, BlockPos blockPos);
    }
}

