package net.minecraft.world.biome.layer;

import net.minecraft.class_2254;
import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.CustomizedWorldProperties;
import net.minecraft.world.level.LevelGeneratorType;

public class SetBaseBiomesLayer extends Layer {
    private Biome[] warmBiomes = new Biome[]{Biome.DESERT, Biome.DESERT, Biome.DESERT, Biome.SAVANNA, Biome.SAVANNA, Biome.PLAINS};
    private Biome[] field_7598 = new Biome[]{Biome.FOREST, Biome.ROOFED_FOREST, Biome.EXTREME_HILLS, Biome.PLAINS, Biome.BIRCH_FOREST, Biome.SWAMPLAND};
    private Biome[] field_7599 = new Biome[]{Biome.FOREST, Biome.EXTREME_HILLS, Biome.TAIGA, Biome.PLAINS};
    private Biome[] coolBiomes = new Biome[]{Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.COLD_TAIGA};
    private final CustomizedWorldProperties properties;

    public SetBaseBiomesLayer(long var1, Layer var3, LevelGeneratorType var4, String var5) {
        super(var1);
        this.field_172 = var3;
        if (var4 == LevelGeneratorType.DEFAULT_1_1) {
            this.warmBiomes = new Biome[]{Biome.DESERT, Biome.FOREST, Biome.EXTREME_HILLS, Biome.SWAMPLAND, Biome.PLAINS, Biome.TAIGA};
            this.properties = null;
        } else if (var4 == LevelGeneratorType.CUSTOMIZED) {
            this.properties = class_2254.method_9186(var5).method_9187();
        } else {
            this.properties = null;
        }
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int[] var5 = this.field_172.method_143(var1, var2, var3, var4);
        int[] var6 = IntArrayCache.get(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.method_145(var8 + var1, var7 + var2);
                int var9 = var5[var8 + var7 * var3];
                int var10 = (var9 & 3840) >> 8;
                var9 &= -3841;
                if (this.properties != null && this.properties.fixedBiome >= 0) {
                    var6[var8 + var7 * var3] = this.properties.fixedBiome;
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
                        var6[var8 + var7 * var3] = this.field_7598[this.nextInt(this.field_7598.length)].id;
                    }
                } else if (var9 == 3) {
                    if (var10 > 0) {
                        var6[var8 + var7 * var3] = Biome.MEGA_TAIGA.id;
                    } else {
                        var6[var8 + var7 * var3] = this.field_7599[this.nextInt(this.field_7599.length)].id;
                    }
                } else if (var9 == 4) {
                    var6[var8 + var7 * var3] = this.coolBiomes[this.nextInt(this.coolBiomes.length)].id;
                } else {
                    var6[var8 + var7 * var3] = Biome.MUSHROOM_ISLAND.id;
                }
            }
        }

        return var6;
    }
}

