package net.minecraft.world.dimension;

public class OverworldDimension extends Dimension {
    @Override
    public DimensionType getType() {
        return DimensionType.OVERWORLD;
    }

    @Override
    public boolean canChunkUnload(int i, int j) {
        return !this.world.isSpawnChunk(i, j);
    }
}

