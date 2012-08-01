package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;

public class StrongholdStructure extends StructureFeature {
    private Biome[] validBiomes = new Biome[]{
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
    private boolean positionsFound;
    private ChunkPos[] positions = new ChunkPos[3];

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        if (!this.positionsFound) {
            Random var3 = new Random();
            var3.setSeed(this.world.getSeed());
            double var4 = var3.nextDouble() * Math.PI * 2.0;

            for (int var6 = 0; var6 < this.positions.length; var6++) {
                double var7 = (1.25 + var3.nextDouble()) * 32.0;
                int var9 = (int)Math.round(Math.cos(var4) * var7);
                int var10 = (int)Math.round(Math.sin(var4) * var7);
                ArrayList var11 = new ArrayList();
                Collections.addAll(var11, this.validBiomes);
                BlockPos var12 = this.world.getBiomeSource().findBiome((var9 << 4) + 8, (var10 << 4) + 8, 112, var11, var3);
                if (var12 != null) {
                    var9 = var12.x >> 4;
                    var10 = var12.z >> 4;
                } else {
                    System.out.println("Placed stronghold in INVALID biome at (" + var9 + ", " + var10 + ")");
                }

                this.positions[var6] = new ChunkPos(var9, var10);
                var4 += (Math.PI * 2) / this.positions.length;
            }

            this.positionsFound = true;
        }

        for (ChunkPos var15 : this.positions) {
            if (var1 == var15.x && var2 == var15.z) {
                System.out.println(var1 + ", " + var2);
                return true;
            }
        }

        return false;
    }

    @Override
    protected List getPotentialPositions() {
        ArrayList var1 = new ArrayList();

        for (ChunkPos var5 : this.positions) {
            if (var5 != null) {
                var1.add(var5.getCenterPos(64));
            }
        }

        return var1;
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        StrongholdStructure__Start var3 = new StrongholdStructure__Start(this.world, this.random, var1, var2);

        while (var3.getPieces().isEmpty() || ((StrongholdPieces__Start)var3.getPieces().get(0)).endPortalRoom == null) {
            var3 = new StrongholdStructure__Start(this.world, this.random, var1, var2);
        }

        return var3;
    }
}

