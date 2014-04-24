package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;

public class BiomeInitLayer extends Layer {
    private Biome[] warmBiomes = new Biome[]{Biome.DESERT, Biome.DESERT, Biome.DESERT, Biome.SAVANNA, Biome.SAVANNA, Biome.PLAINS};
    private Biome[] temperateBiomes = new Biome[]{Biome.FOREST, Biome.ROOFED_FOREST, Biome.EXTREME_HILLS, Biome.PLAINS, Biome.BIRCH_FOREST, Biome.SWAMPLAND};
    private Biome[] coolBiomes = new Biome[]{Biome.FOREST, Biome.EXTREME_HILLS, Biome.TAIGA, Biome.PLAINS};
    private Biome[] snowyBiomes = new Biome[]{Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.COLD_TAIGA};
    private final OverworldGeneratorOptions options;

    public BiomeInitLayer(long var1, Layer var3, WorldGeneratorType var4, String var5) {
        super(var1);
        this.parent = var3;
        if (var4 == WorldGeneratorType.DEFAULT_1_1) {
            this.warmBiomes = new Biome[]{Biome.DESERT, Biome.FOREST, Biome.EXTREME_HILLS, Biome.SWAMPLAND, Biome.PLAINS, Biome.TAIGA};
            this.options = null;
        } else if (var4 == WorldGeneratorType.CUSTOMIZED) {
            this.options = OverworldGeneratorOptions__Builder.fromJson(var5).build();
        } else {
            this.options = null;
        }
    }

    @Override
    public int[] getArea(int var1, int var2, int var3, int var4) {
        int[] var5 = this.parent.getArea(var1, var2, var3, var4);
        int[] var6 = IntCache.push(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.setChunkSeed(var8 + var1, var7 + var2);
                int var9 = var5[var8 + var7 * var3];
                int var10 = (var9 & 3840) >> 8;
                var9 &= -3841;
                if (this.options != null && this.options.fixedBiome >= 0) {
                    var6[var8 + var7 * var3] = this.options.fixedBiome;
                } else if (isOcean(var9)) {
                    var6[var8 + var7 * var3] = var9;
                } else if (var9 == Biome.MUSHROOM_ISLAND.id) {
                    var6[var8 + var7 * var3] = var9;
                } else if (var9 == 1) {
                    if (var10 > 0) {
                        if (this.nextInt(3) == 0) {
                            var6[var8 + var7 * var3] = Biome.MESA_PLATEAU.id;
                        } else {
                            var6[var8 + var7 * var3] = Biome.MESA_PLATEAU_F.id;
                        }
                    } else {
                        var6[var8 + var7 * var3] = this.warmBiomes[this.nextInt(this.warmBiomes.length)].id;
                    }
                } else if (var9 == 2) {
                    if (var10 > 0) {
                        var6[var8 + var7 * var3] = Biome.JUNGLE.id;
                    } else {
                        var6[var8 + var7 * var3] = this.temperateBiomes[this.nextInt(this.temperateBiomes.length)].id;
                    }
                } else if (var9 == 3) {
                    if (var10 > 0) {
                        var6[var8 + var7 * var3] = Biome.MEGA_TAIGA.id;
                    } else {
                        var6[var8 + var7 * var3] = this.coolBiomes[this.nextInt(this.coolBiomes.length)].id;
                    }
                } else if (var9 == 4) {
                    var6[var8 + var7 * var3] = this.snowyBiomes[this.nextInt(this.snowyBiomes.length)].id;
                } else {
                    var6[var8 + var7 * var3] = Biome.MUSHROOM_ISLAND.id;
                }
            }
        }

        return var6;
    }
}

