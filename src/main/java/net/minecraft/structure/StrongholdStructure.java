package net.minecraft.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.ChunkPos;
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

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
        if (!this.initialized) {
            Random var3 = new Random();
            var3.setSeed(this.world.getSeed());
            double var4 = var3.nextDouble() * Math.PI * 2.0;

            for (int var6 = 0; var6 < this.count.length; var6++) {
                double var7 = (1.25 + var3.nextDouble()) * 32.0;
                int var9 = (int)Math.round(Math.cos(var4) * var7);
                int var10 = (int)Math.round(Math.sin(var4) * var7);
                ArrayList var11 = new ArrayList();
                Collections.addAll(var11, this.field_18);
                Vec3i var12 = this.world.getBiomeSource().method_3855((var9 << 4) + 8, (var10 << 4) + 8, 112, var11, var3);
                if (var12 != null) {
                    var9 = var12.x >> 4;
                    var10 = var12.z >> 4;
                } else {
                    System.out.println("Placed stronghold in INVALID biome at (" + var9 + ", " + var10 + ")");
                }

                this.count[var6] = new ChunkPos(var9, var10);
                var4 += (Math.PI * 2) / this.count.length;
            }

            this.initialized = true;
        }

        for (ChunkPos var15 : this.count) {
            if (var1 == var15.x && var2 == var15.z) {
                System.out.println(var1 + ", " + var2);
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

