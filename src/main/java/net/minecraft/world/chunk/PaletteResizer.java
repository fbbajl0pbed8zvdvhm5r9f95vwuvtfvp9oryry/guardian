package net.minecraft.world.chunk;

interface PaletteResizer<T> {
    int onResize(int i, T object);
}

