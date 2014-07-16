package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
final class BiomeColors__07027557 implements BiomeColors__ColorProvider {
    @Override
    public int getColor(Biome var1, BlockPos var2) {
        return var1.getFoliageColor(var2);
    }
}

