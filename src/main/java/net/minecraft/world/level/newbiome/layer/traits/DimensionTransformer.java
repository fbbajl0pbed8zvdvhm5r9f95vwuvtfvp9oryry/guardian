package net.minecraft.world.level.newbiome.layer.traits;

public interface DimensionTransformer {
    int getParentX(int x);

    int getParentY(int z);
}

