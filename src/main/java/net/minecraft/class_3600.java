package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RenderBlockView;

public interface class_3600 extends RenderBlockView {
    @Environment(EnvType.CLIENT)
    int method_8578(BlockPos blockPos, int i);
}

