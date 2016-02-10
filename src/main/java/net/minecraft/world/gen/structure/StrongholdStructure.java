package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class StrongholdStructure extends StructureFeature {
    private List<Biome> validBiomes;
    private boolean positionsFound;
    private ChunkPos[] positions = new ChunkPos[128];
    private double distance = 32.0;
    private int spread = 3;

    public StrongholdStructure() {
        this.validBiomes = Lists.newArrayList();

        for (Biome biome : Biome.REGISTRY) {
            if (biome != null && biome.getDepth() > 0.0F) {
                this.validBiomes.add(biome);
            }
        }
    }

    public StrongholdStructure(Map<String, String> map) {
        this();

        for (Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("distance")) {
                this.distance = MathHelper.parseDouble(entry.getValue(), this.distance, 1.0);
            } else if (entry.getKey().equals("count")) {
                this.positions = new ChunkPos[MathHelper.parseInt(entry.getValue(), this.positions.length, 1)];
            } else if (entry.getKey().equals("spread")) {
                this.spread = MathHelper.parseInt(entry.getValue(), this.spread, 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Stronghold";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        if (!this.positionsFound) {
            Random random = new Random();
            random.setSeed(this.world.getSeed());
            double d = random.nextDouble() * Math.PI * 2.0;
            int k = 0;
            int l = 0;

            for (int m = 0; m < this.positions.length; m++) {
                double e = 4.0 * this.distance + this.distance * k * 6.0 + (random.nextDouble() - 0.5) * (this.distance * 2.5);
                int n = (int)Math.round(Math.cos(d) * e);
                int o = (int)Math.round(Math.sin(d) * e);
                BlockPos blockPos = this.world.getBiomeSource().findBiome((n << 4) + 8, (o << 4) + 8, 112, this.validBiomes, random);
                if (blockPos != null) {
                    n = blockPos.getX() >> 4;
                    o = blockPos.getZ() >> 4;
                }

                this.positions[m] = new ChunkPos(n, o);
                d += (Math.PI * 2) / this.spread;
                if (++l == this.spread) {
                    k++;
                    l = 0;
                    this.spread = this.spread + 2 * this.spread / (k + 1);
                    this.spread = Math.min(this.spread, this.positions.length - m);
                    d += random.nextDouble() * Math.PI * 2.0;
                }
            }

            this.positionsFound = true;
        }

        for (ChunkPos chunkPos : this.positions) {
            if (i == chunkPos.x && j == chunkPos.z) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected List<BlockPos> getPotentialPositions() {
        List<BlockPos> list = Lists.newArrayList();

        for (ChunkPos chunkPos : this.positions) {
            if (chunkPos != null) {
                list.add(chunkPos.getCenterPos(64));
            }
        }

        return list;
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        StrongholdStructure.Start start = new StrongholdStructure.Start(this.world, this.random, i, j);

        while (start.getPieces().isEmpty() || ((StrongholdPieces.Start)start.getPieces().get(0)).endPortalRoom == null) {
            start = new StrongholdStructure.Start(this.world, this.random, i, j);
        }

        return start;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int i, int j) {
            super(i, j);
            StrongholdPieces.resetWeights();
            StrongholdPieces.Start start = new StrongholdPieces.Start(0, random, (i << 4) + 2, (j << 4) + 2);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, random);
            List<StructurePiece> list = start.children;

            while (!list.isEmpty()) {
                int k = random.nextInt(list.size());
                StructurePiece structurePiece = list.remove(k);
                structurePiece.addChildren(start, this.pieces, random);
            }

            this.findBounds();
            this.moveBelowSeaLevel(world, random, 10);
        }
    }
}

