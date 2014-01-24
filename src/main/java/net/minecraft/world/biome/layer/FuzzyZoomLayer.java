package net.minecraft.world.biome.layer;

public class FuzzyZoomLayer extends NormalZoomLayer {
    public FuzzyZoomLayer(long var1, Layer var3) {
        super(var1, var3);
    }

    @Override
    protected int getModeOrRandom(int var1, int var2, int var3, int var4) {
        return this.pickInt(var1, var2, var3, var4);
    }
}

