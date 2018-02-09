package net.minecraft.world.biome.area;

public interface AreaFactory<A extends Area> {
    A make(ParentArea parentArea);
}

