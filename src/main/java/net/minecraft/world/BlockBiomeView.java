package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

public interface BlockBiomeView extends BlockView {
    Biome getBiome(BlockPos blockPos);

    int getLight(LightType lightType, BlockPos blockPos);

    default boolean hasSkyAccess(BlockPos blockPos) {
        return this.getLight(LightType.SKY, blockPos) >= this.getMaxLight();
    }

    @Environment(EnvType.CLIENT)
    default int getLightColor(BlockPos blockPos, int i) {
        int j = this.getLight(LightType.SKY, blockPos);
        int k = this.getLight(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }
}

