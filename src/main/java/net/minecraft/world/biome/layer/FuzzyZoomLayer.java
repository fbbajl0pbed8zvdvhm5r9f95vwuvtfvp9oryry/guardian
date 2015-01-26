package net.minecraft.world.biome.layer;

public class FuzzyZoomLayer extends NormalZoomLayer {
    public FuzzyZoomLayer(long l, Layer layer) {
        super(l, layer);
    }

    @Override
    protected int getModeOrRandom(int i, int j, int k, int l) {
        return this.pickInt(i, j, k, l);
    }
}

