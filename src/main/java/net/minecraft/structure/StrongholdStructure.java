package net.minecraft.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.class_10;

public class StrongholdStructure extends StructureFeature {
    private Biome[] field_18 = new Biome[]{
        Biome.DESERT,
        Biome.FOREST,
        Biome.EXTREME_HILLS,
        Biome.SWAMPLAND,
        Biome.TAIGA,
        Biome.ICE_PLAINS,
        Biome.ICE_MOUNTAINS,
        Biome.DESERT_HILLS,
        Biome.FOREST_HILLS,
        Biome.EXTREME_HILLS_EDGE,
        Biome.JUNGLE,
        Biome.JUNGLE_HILLS
    };
    private boolean initialized;
    private ChunkPos[] count = new ChunkPos[3];
    private double distance = 32.0;
    private int spread = 3;

    public StrongholdStructure() {
    }

    public StrongholdStructure(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.distance = MathHelper.parseDouble((String)var3.getValue(), this.distance, 1.0);
            } else if (((String)var3.getKey()).equals("count")) {
                this.count = new ChunkPos[MathHelper.parseInt((String)var3.getValue(), this.count.length, 1)];
            } else if (((String)var3.getKey()).equals("spread")) {
                this.spread = MathHelper.parseInt((String)var3.getValue(), this.spread, 1);
            }
        }
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
        if (!this.initialized) {
            Random var3 = new Random();
            var3.setSeed(this.world.getSeed());
            double var4 = var3.nextDouble() * Math.PI * 2.0;
            int var6 = 1;

            for (int var7 = 0; var7 < this.count.length; var7++) {
                double var8 = (1.25 * var6 + var3.nextDouble()) * (this.distance * var6);
                int var10 = (int)Math.round(Math.cos(var4) * var8);
                int var11 = (int)Math.round(Math.sin(var4) * var8);
                ArrayList var12 = new ArrayList();
                Collections.addAll(var12, this.field_18);
                Vec3i var13 = this.world.getBiomeSource().method_3855((var10 << 4) + 8, (var11 << 4) + 8, 112, var12, var3);
                if (var13 != null) {
                    var10 = var13.x >> 4;
                    var11 = var13.z >> 4;
                }

                this.count[var7] = new ChunkPos(var10, var11);
                var4 += (Math.PI * 2) * var6 / this.spread;
                if (var7 == this.spread) {
                    var6 += 2 + var3.nextInt(5);
                    this.spread = this.spread + 1 + var3.nextInt(2);
                }
            }

            this.initialized = true;
        }

        for (ChunkPos var16 : this.count) {
            if (var1 == var16.x && var2 == var16.z) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected List method_50() {
        ArrayList var1 = new ArrayList();

        for (ChunkPos var5 : this.count) {
            if (var5 != null) {
                var1.add(var5.getCenter(64));
            }
        }

        return var1;
    }

    @Override
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        class_10 var3 = new class_10(this.world, this.random, var1, var2);

        while (var3.getChildren().isEmpty() || ((class_27)var3.getChildren().get(0)).field_52 == null) {
            var3 = new class_10(this.world, this.random, var1, var2);
        }

        return var3;
    }
}

