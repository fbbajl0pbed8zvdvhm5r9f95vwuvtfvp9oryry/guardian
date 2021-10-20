package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public interface PositionalRandomFactory {
    default RandomSource at(BlockPos blockPos) {
        return this.at(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    default RandomSource fromHashOf(ResourceLocation resourceLocation) {
        return resourceLocation.getNamespace().equals("minecraft") ? this.fromHashOf(resourceLocation.getPath()) : this.fromHashOf(resourceLocation.toString());
    }

    RandomSource fromHashOf(String var1);

    RandomSource at(int var1, int var2, int var3);

    @VisibleForTesting
    void parityConfigString(StringBuilder var1);
}

