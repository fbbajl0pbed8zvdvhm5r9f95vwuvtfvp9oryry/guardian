package net.minecraft.world.level.newbiome.layer.traits;

/**
 * A transformer which offsets the parent center position by (-1, -1).
 */
public interface DimensionOffset1Transformer extends DimensionTransformer {
    @Override
    default int getParentX(int x) {
        return x - 1;
    }

    @Override
    default int getParentY(int z) {
        return z - 1;
    }
}

