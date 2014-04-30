package net.minecraft.world.biome.layer;

import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;

public abstract class Layer {
    private long localWorldSeed;
    protected Layer parent;
    private long chunkSeed;
    protected long seed;

    public static Layer[] init(long var0, WorldGeneratorType var2, String var3) {
        Layer var4 = new IslandLayer(1L);
        var4 = new FuzzyZoomLayer(2000L, var4);
        var4 = new AddIslandLayer(1L, var4);
        var4 = new NormalZoomLayer(2001L, var4);
        var4 = new AddIslandLayer(2L, var4);
        var4 = new AddIslandLayer(50L, var4);
        var4 = new AddIslandLayer(70L, var4);
        var4 = new RemoveTooMuchOceanLayer(2L, var4);
        var4 = new AddSnowLayer(2L, var4);
        var4 = new AddIslandLayer(3L, var4);
        var4 = new AddEdgeLayer(2L, var4, AddEdgeLayer__Mode.COOL_WARM);
        var4 = new AddEdgeLayer(2L, var4, AddEdgeLayer__Mode.HEAT_ICE);
        var4 = new AddEdgeLayer(3L, var4, AddEdgeLayer__Mode.SPECIAL);
        var4 = new NormalZoomLayer(2002L, var4);
        var4 = new NormalZoomLayer(2003L, var4);
        var4 = new AddIslandLayer(4L, var4);
        var4 = new AddMushroomIslandLayer(5L, var4);
        var4 = new AddDeepOceanLayer(4L, var4);
        var4 = NormalZoomLayer.zoom(1000L, var4, 0);
        OverworldGeneratorOptions var5 = null;
        int var6 = 4;
        int var7 = var6;
        if (var2 == WorldGeneratorType.CUSTOMIZED && var3.length() > 0) {
            var5 = OverworldGeneratorOptions__Builder.fromJson(var3).build();
            var6 = var5.biomeSize;
            var7 = var5.riverSize;
        }

        if (var2 == WorldGeneratorType.LARGE_BIOMES) {
            var6 = 6;
        }

        Layer var8 = var4;
        var8 = NormalZoomLayer.zoom(1000L, var8, 0);
        var8 = new RiverInitLayer(100L, var8);
        OceanRiverMixerLayer var9 = var4;
        var9 = new BiomeInitLayer(200L, var9, var2, var3);
        var9 = NormalZoomLayer.zoom(1000L, var9, 2);
        var9 = new BiomeEdgeLayer(1000L, var9);
        Layer var10 = var8;
        var10 = NormalZoomLayer.zoom(1000L, var10, 2);
        var9 = new RegionHillsLayer(1000L, var9, var10);
        var8 = NormalZoomLayer.zoom(1000L, var8, 2);
        var8 = NormalZoomLayer.zoom(1000L, var8, var7);
        var8 = new RiverLayer(1L, var8);
        var8 = new SmoothLayer(1000L, var8);
        var9 = new AddSunflowerPlainsLayer(1001L, var9);

        for (int var11 = 0; var11 < var6; var11++) {
            var9 = new NormalZoomLayer(1000 + var11, var9);
            if (var11 == 0) {
                var9 = new AddIslandLayer(3L, var9);
            }

            if (var11 == 1 || var6 == 1) {
                var9 = new ShoreLayer(1000L, var9);
            }
        }

        var9 = new SmoothLayer(1000L, var9);
        var9 = new OceanRiverMixerLayer(100L, var9, var8);
        OceanRiverMixerLayer var46 = var9;
        VoronoiZoomLayer var12 = new VoronoiZoomLayer(10L, var9);
        var9.setLocalWorldSeed(var0);
        var12.setLocalWorldSeed(var0);
        return new Layer[]{var9, var12, var46};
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

    protected static boolean isSame(int var0, int var1) {
        if (var0 == var1) {
            return true;
        }

        if (var0 != Biome.MESA_PLATEAU_F.id && var0 != Biome.MESA_PLATEAU.id) {
            Biome var2 = Biome.byId(var0);
            Biome var3 = Biome.byId(var1);

            try {
                return var2 != null && var3 != null ? var2.is(var3) : false;
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.of(var7, "Comparing biomes");
                CrashReportCategory var6 = var5.addCategory("Biomes being compared");
                var6.add("Biome A ID", var0);
                var6.add("Biome B ID", var1);
                var6.add("Biome A", new Layer__26875692(var2));
                var6.add("Biome B", new Layer__52146586(var3));
                throw new CrashException(var5);
            }
        } else {
            return var1 == Biome.MESA_PLATEAU_F.id || var1 == Biome.MESA_PLATEAU.id;
        }
    }

    protected static boolean isOcean(int var0) {
        return var0 == Biome.OCEAN.id || var0 == Biome.DEEP_OCEAN.id || var0 == Biome.FROZEN_OCEAN.id;
    }

    protected int pickInt(int... var1) {
        return var1[this.nextInt(var1.length)];
    }

    protected int getModeOrRandom(int var1, int var2, int var3, int var4) {
        if (var2 == var3 && var3 == var4) {
            return var2;
        } else if (var1 == var2 && var1 == var3) {
            return var1;
        } else if (var1 == var2 && var1 == var4) {
            return var1;
        } else if (var1 == var3 && var1 == var4) {
            return var1;
        } else if (var1 == var2 && var3 != var4) {
            return var1;
        } else if (var1 == var3 && var2 != var4) {
            return var1;
        } else if (var1 == var4 && var2 != var3) {
            return var1;
        } else if (var2 == var3 && var1 != var4) {
            return var2;
        } else if (var2 == var4 && var1 != var3) {
            return var2;
        } else {
            return var3 == var4 && var1 != var2 ? var3 : this.pickInt(var1, var2, var3, var4);
        }
    }
}

