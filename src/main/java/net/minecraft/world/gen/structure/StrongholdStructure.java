package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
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
    private double distance = 32.0;
    private int spread = 3;

    public StrongholdStructure() {
    }

    public StrongholdStructure(Map<String, String> var1) {
        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.distance = MathHelper.parseDouble((String)var3.getValue(), this.distance, 1.0);
            } else if (((String)var3.getKey()).equals("count")) {
                this.positions = new ChunkPos[MathHelper.parseInt((String)var3.getValue(), this.positions.length, 1)];
            } else if (((String)var3.getKey()).equals("spread")) {
                this.spread = MathHelper.parseInt((String)var3.getValue(), this.spread, 1);
            }
        }
    }

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        if (!this.positionsFound) {
            Random var3 = new Random();
            var3.setSeed(this.world.getSeed());
            double var4 = var3.nextDouble() * Math.PI * 2.0;
            int var6 = 1;

            for (int var7 = 0; var7 < this.positions.length; var7++) {
                double var8 = (1.25 * var6 + var3.nextDouble()) * (this.distance * var6);
                int var10 = (int)Math.round(Math.cos(var4) * var8);
                int var11 = (int)Math.round(Math.sin(var4) * var8);
                ArrayList var12 = new ArrayList();
                Collections.addAll(var12, this.validBiomes);
                BlockPos var13 = this.world.getBiomeSource().findBiome((var10 << 4) + 8, (var11 << 4) + 8, 112, var12, var3);
                if (var13 != null) {
                    var10 = var13.x >> 4;
                    var11 = var13.z >> 4;
                }

                this.positions[var7] = new ChunkPos(var10, var11);
                var4 += (Math.PI * 2) * var6 / this.spread;
                if (var7 == this.spread) {
                    var6 += 2 + var3.nextInt(5);
                    this.spread = this.spread + 1 + var3.nextInt(2);
                }
            }

            this.positionsFound = true;
        }

        for (ChunkPos var16 : this.positions) {
            if (var1 == var16.x && var2 == var16.z) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected List<BlockPos> getPotentialPositions() {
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

