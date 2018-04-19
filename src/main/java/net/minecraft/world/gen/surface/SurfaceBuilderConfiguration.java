package net.minecraft.world.gen.surface;

import net.minecraft.block.state.BlockState;

public interface SurfaceBuilderConfiguration {
    BlockState getTopMaterial();

    BlockState getUnderMaterial();
}

