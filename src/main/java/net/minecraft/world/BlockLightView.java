package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

public interface BlockLightView extends WorldView {
    @Environment(EnvType.CLIENT)
    int getLightColor(BlockPos blockPos, int i);
}

