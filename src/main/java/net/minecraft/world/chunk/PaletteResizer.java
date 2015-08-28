package net.minecraft.world.chunk;

import net.minecraft.block.state.BlockState;

interface PaletteResizer {
    int resize(int i, BlockState blockState);
}

