package net.minecraft.world.level.newbiome.layer.traits;

/**
 * A no-op offset transformer.
 */
public interface DimensionOffset0Transformer extends DimensionTransformer {
    @Override
    default int getParentX(int x) {
        return x;
    }

    @Override
    default int getParentY(int z) {
        return z;
    }
}

