package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.level.LevelGeneratorType;

public class SetBaseBiomesLayer extends Layer {
    private Biome[] field_166 = new Biome[]{Biome.DESERT, Biome.FOREST, Biome.EXTREME_HILLS, Biome.SWAMPLAND, Biome.PLAINS, Biome.TAIGA, Biome.JUNGLE};

    public SetBaseBiomesLayer(long var1, Layer var3, LevelGeneratorType var4) {
        super(var1);
        this.field_172 = var3;
        if (var4 == LevelGeneratorType.DEFAULT_1_1) {
            this.field_166 = new Biome[]{Biome.DESERT, Biome.FOREST, Biome.EXTREME_HILLS, Biome.SWAMPLAND, Biome.PLAINS, Biome.TAIGA};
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
                if (var9 == 0) {
                    var6[var8 + var7 * var3] = 0;
                } else if (var9 == Biome.MUSHROOM_ISLAND.id) {
                    var6[var8 + var7 * var3] = var9;
                } else if (var9 == 1) {
                    var6[var8 + var7 * var3] = this.field_166[this.nextInt(this.field_166.length)].id;
                } else {
                    int var10 = this.field_166[this.nextInt(this.field_166.length)].id;
                    if (var10 == Biome.TAIGA.id) {
                        var6[var8 + var7 * var3] = var10;
                    } else {
                        var6[var8 + var7 * var3] = Biome.ICE_PLAINS.id;
                    }
                }
            }
        }

        return var6;
    }
}

