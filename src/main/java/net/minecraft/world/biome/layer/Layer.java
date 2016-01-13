package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;

public abstract class Layer {
    private long localWorldSeed;
    protected Layer parent;
    private long chunkSeed;
    protected long seed;

    public static Layer[] init(long l, WorldGeneratorType worldGeneratorType, String string) {
        Layer layer = new IslandLayer(1L);
        layer = new FuzzyZoomLayer(2000L, layer);
        layer = new AddIslandLayer(1L, layer);
        layer = new NormalZoomLayer(2001L, layer);
        layer = new AddIslandLayer(2L, layer);
        layer = new AddIslandLayer(50L, layer);
        layer = new AddIslandLayer(70L, layer);
        layer = new RemoveTooMuchOceanLayer(2L, layer);
        layer = new AddSnowLayer(2L, layer);
        layer = new AddIslandLayer(3L, layer);
        layer = new AddEdgeLayer(2L, layer, AddEdgeLayer.Mode.COOL_WARM);
        layer = new AddEdgeLayer(2L, layer, AddEdgeLayer.Mode.HEAT_ICE);
        layer = new AddEdgeLayer(3L, layer, AddEdgeLayer.Mode.SPECIAL);
        layer = new NormalZoomLayer(2002L, layer);
        layer = new NormalZoomLayer(2003L, layer);
        layer = new AddIslandLayer(4L, layer);
        layer = new AddMushroomIslandLayer(5L, layer);
        layer = new AddDeepOceanLayer(4L, layer);
        layer = NormalZoomLayer.zoom(1000L, layer, 0);
        OverworldGeneratorOptions overworldGeneratorOptions = null;
        int i = 4;
        int j = i;
        if (worldGeneratorType == WorldGeneratorType.CUSTOMIZED && !string.isEmpty()) {
            overworldGeneratorOptions = OverworldGeneratorOptions.Builder.fromJson(string).build();
            i = overworldGeneratorOptions.biomeSize;
            j = overworldGeneratorOptions.riverSize;
        }

        if (worldGeneratorType == WorldGeneratorType.LARGE_BIOMES) {
            i = 6;
        }

        Layer layer2 = layer;
        layer2 = NormalZoomLayer.zoom(1000L, layer2, 0);
        layer2 = new RiverInitLayer(100L, layer2);
        Layer layer3 = layer;
        layer3 = new BiomeInitLayer(200L, layer3, worldGeneratorType, string);
        layer3 = NormalZoomLayer.zoom(1000L, layer3, 2);
        layer3 = new BiomeEdgeLayer(1000L, layer3);
        Layer layer4 = layer2;
        layer4 = NormalZoomLayer.zoom(1000L, layer4, 2);
        layer3 = new RegionHillsLayer(1000L, layer3, layer4);
        layer2 = NormalZoomLayer.zoom(1000L, layer2, 2);
        layer2 = NormalZoomLayer.zoom(1000L, layer2, j);
        layer2 = new RiverLayer(1L, layer2);
        layer2 = new SmoothLayer(1000L, layer2);
        layer3 = new AddSunflowerPlainsLayer(1001L, layer3);

        for (int k = 0; k < i; k++) {
            layer3 = new NormalZoomLayer(1000 + k, layer3);
            if (k == 0) {
                layer3 = new AddIslandLayer(3L, layer3);
            }

            if (k == 1 || i == 1) {
                layer3 = new ShoreLayer(1000L, layer3);
            }
        }

        layer3 = new SmoothLayer(1000L, layer3);
        layer3 = new OceanRiverMixerLayer(100L, layer3, layer2);
        Layer layer5 = layer3;
        Layer layer6 = new VoronoiZoomLayer(10L, layer3);
        layer3.setLocalWorldSeed(l);
        layer6.setLocalWorldSeed(l);
        return new Layer[]{layer3, layer6, layer5};
    }

    public Layer(long l) {
        this.seed = l;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += l;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += l;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed += l;
    }

    public void setLocalWorldSeed(long l) {
        this.localWorldSeed = l;
        if (this.parent != null) {
            this.parent.setLocalWorldSeed(l);
        }

        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
        this.localWorldSeed = this.localWorldSeed * (this.localWorldSeed * 6364136223846793005L + 1442695040888963407L);
        this.localWorldSeed = this.localWorldSeed + this.seed;
    }

    public void setChunkSeed(long l, long m) {
        this.chunkSeed = this.localWorldSeed;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += l;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += m;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += l;
        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += m;
    }

    protected int nextInt(int i) {
        int j = (int)((this.chunkSeed >> 24) % i);
        if (j < 0) {
            j += i;
        }

        this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed = this.chunkSeed + this.localWorldSeed;
        return j;
    }

    public abstract int[] getArea(int i, int j, int k, int l);

    protected static boolean isSame(int i, int j) {
        if (i == j) {
            return true;
        } else {
            Biome biome = Biome.byId(i);
            Biome biome2 = Biome.byId(j);
            if (biome == null || biome2 == null) {
                return false;
            } else {
                return biome != Biomes.MESA_ROCK && biome != Biomes.MESA_CLEAR_ROCK
                    ? biome == biome2 || biome.getType() == biome2.getType()
                    : biome2 == Biomes.MESA_ROCK || biome2 == Biomes.MESA_CLEAR_ROCK;
            }
        }
    }

    protected static boolean isOcean(int i) {
        Biome biome = Biome.byId(i);
        return biome == Biomes.OCEAN || biome == Biomes.DEEP_OCEAN || biome == Biomes.FROZEN_OCEAN;
    }

    protected int pickInt(int... is) {
        return is[this.nextInt(is.length)];
    }

    protected int getModeOrRandom(int i, int j, int k, int l) {
        if (j == k && k == l) {
            return j;
        } else if (i == j && i == k) {
            return i;
        } else if (i == j && i == l) {
            return i;
        } else if (i == k && i == l) {
            return i;
        } else if (i == j && k != l) {
            return i;
        } else if (i == k && j != l) {
            return i;
        } else if (i == l && j != k) {
            return i;
        } else if (j == k && i != l) {
            return j;
        } else if (j == l && i != k) {
            return j;
        } else {
            return k == l && i != j ? k : this.pickInt(i, j, k, l);
        }
    }
}

