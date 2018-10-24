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
    default int getBrightness(LightType lightType, BlockPos blockPos) {
        if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
            int i = this.getLight(lightType, blockPos.up());
            int j = this.getLight(lightType, blockPos.east());
            int k = this.getLight(lightType, blockPos.west());
            int l = this.getLight(lightType, blockPos.south());
            int m = this.getLight(lightType, blockPos.north());
            if (j > i) {
                i = j;
            }

            if (k > i) {
                i = k;
            }

            if (l > i) {
                i = l;
            }

            if (m > i) {
                i = m;
            }

            return i;
        } else {
            return this.getLight(lightType, blockPos);
        }
    }

    @Environment(EnvType.CLIENT)
    default int getLightColor(BlockPos blockPos, int i) {
        int j = this.getBrightness(LightType.SKY, blockPos);
        int k = this.getBrightness(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }
}

