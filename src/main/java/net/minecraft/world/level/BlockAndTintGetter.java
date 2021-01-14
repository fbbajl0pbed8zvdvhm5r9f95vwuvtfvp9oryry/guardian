package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.lighting.LevelLightEngine;

public interface BlockAndTintGetter extends BlockGetter {
    @Environment(EnvType.CLIENT)
    float getShade(Direction direction, boolean isShade);

    LevelLightEngine getLightEngine();

    default int getBrightness(LightLayer lightType, BlockPos blockPos) {
        return this.getLightEngine().getLayerListener(lightType).getLightValue(blockPos);
    }

    @Environment(EnvType.CLIENT)
    int getBlockTint(BlockPos blockPos, ColorResolver colorResolver);

    default int getRawBrightness(BlockPos blockPos, int amount) {
        return this.getLightEngine().getRawBrightness(blockPos, amount);
    }

    default boolean canSeeSky(BlockPos blockPos) {
        return this.getBrightness(LightLayer.SKY, blockPos) >= this.getMaxLightLevel();
    }
}

