package net.minecraft.world.biome.layer;

import net.minecraft.world.gen.WorldGeneratorType;

public abstract class Layer {
    private long localWorldSeed;
    protected Layer parent;
    private long chunkSeed;
    private long seed;

    public static Layer[] init(long var0, WorldGeneratorType var2) {
        IslandLayer var3 = new IslandLayer(1L);
        FuzzyZoomLayer var9 = new FuzzyZoomLayer(2000L, var3);
        AddIslandLayer var10 = new AddIslandLayer(1L, var9);
        NormalZoomLayer var11 = new NormalZoomLayer(2001L, var10);
        AddIslandLayer var12 = new AddIslandLayer(2L, var11);
        AddSnowyBiomesLayer var13 = new AddSnowyBiomesLayer(2L, var12);
        NormalZoomLayer var14 = new NormalZoomLayer(2002L, var13);
        AddIslandLayer var15 = new AddIslandLayer(3L, var14);
        NormalZoomLayer var16 = new NormalZoomLayer(2003L, var15);
        AddIslandLayer var17 = new AddIslandLayer(4L, var16);
        AddMushroomIslandLayer var18 = new AddMushroomIslandLayer(5L, var17);
        byte var4 = 4;
        if (var2 == WorldGeneratorType.LARGE_BIOMES) {
            var4 = 6;
        }

        Layer var5 = var18;
        var5 = NormalZoomLayer.zoom(1000L, var5, 0);
        var5 = new RiverInitLayer(100L, var5);
        var5 = NormalZoomLayer.zoom(1000L, var5, var4 + 2);
        var5 = new RiverLayer(1L, var5);
        var5 = new SmoothLayer(1000L, var5);
        OceanRiverMixerLayer var6 = var18;
        var6 = NormalZoomLayer.zoom(1000L, var6, 0);
        var6 = new BiomeInitLayer(200L, var6, var2);
        var6 = NormalZoomLayer.zoom(1000L, var6, 2);
        var6 = new RegionHillsLayer(1000L, var6);

        for (int var7 = 0; var7 < var4; var7++) {
            var6 = new NormalZoomLayer(1000 + var7, var6);
            if (var7 == 0) {
                var6 = new AddIslandLayer(3L, var6);
            }

            if (var7 == 1) {
                var6 = new ShoreLayer(1000L, var6);
            }

            if (var7 == 1) {
                var6 = new HumidLakesLayer(1000L, var6);
            }
        }

        var6 = new SmoothLayer(1000L, var6);
        var6 = new OceanRiverMixerLayer(100L, var6, var5);
        OceanRiverMixerLayer var30 = var6;
        VoronoiZoomLayer var8 = new VoronoiZoomLayer(10L, var6);
        var6.setLocalWorldSeed(var0);
        var8.setLocalWorldSeed(var0);
        return new Layer[]{var6, var8, var30};
    }

    public Layer(long var1) {
        this.seed = var1;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += var1;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += var1;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += var1;
    }

    public void setLocalWorldSeed(long var1) {
        this.localWorldSeed = var1;
        if (this.parent != null) {
            this.parent.setLocalWorldSeed(var1);
        }

        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
    }

    public void setChunkSeed(long var1, long var3) {
        this.chunkSeed = this.localWorldSeed;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += var1;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += var3;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += var1;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += var3;
    }

    protected int nextInt(int var1) {
        int var2 = (int)((this.chunkSeed >> 24) % var1);
        if (var2 < 0) {
            var2 += var1;
        }

        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed = this.chunkSeed + this.localWorldSeed;
        return var2;
    }

    public abstract int[] getArea(int i, int j, int k, int l);
}

