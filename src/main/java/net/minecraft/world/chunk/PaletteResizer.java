package net.minecraft.world.chunk;

interface PaletteResizer<T> {
    int resize(int i, T object);
}

