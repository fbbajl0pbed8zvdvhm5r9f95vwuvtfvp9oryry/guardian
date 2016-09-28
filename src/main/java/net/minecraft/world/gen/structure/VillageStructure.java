package net.minecraft.world.gen.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class VillageStructure extends StructureFeature {
    public static final List<Biome> VALID_BIOMES = Arrays.asList(Biomes.PLAINS, Biomes.DESERT, Biomes.SAVANNA, Biomes.TAIGA);
    private int size;
    private int distance = 32;
    private final int minDistance = 8;

    public VillageStructure() {
    }

    public VillageStructure(Map<String, String> map) {
        this();

        for (Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("size")) {
                this.size = MathHelper.parseInt(entry.getValue(), this.size, 0);
            } else if (entry.getKey().equals("distance")) {
                this.distance = MathHelper.parseInt(entry.getValue(), this.distance, 9);
            }
        }
    }

    @Override
    public String getName() {
        return "Village";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i;
        int l = j;
        if (i < 0) {
            i -= this.distance - 1;
        }

        if (j < 0) {
            j -= this.distance - 1;
        }

        int m = i / this.distance;
        int n = j / this.distance;
        Random random = this.world.setRandomSeed(m, n, 10387312);
        m *= this.distance;
        n *= this.distance;
        m += random.nextInt(this.distance - 8);
        n += random.nextInt(this.distance - 8);
        i = k;
        j = l;
        if (i == m && j == n) {
            boolean bl = this.world.getBiomeSource().isBiomeWithin(i * 16 + 8, j * 16 + 8, 0, VALID_BIOMES);
            if (bl) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        this.world = world;
        return findNearestPosition(world, this, blockPos, this.distance, 8, 10387312, false, 100, bl);
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new VillageStructure.Start(this.world, this.random, i, j, this.size);
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(World world, Random random, int i, int j, int k) {
            super(i, j);
            List<VillagePieces.VillagePieceWeight> list = VillagePieces.getPieceWeights(random, k);
            VillagePieces.Start start = new VillagePieces.Start(world.getBiomeSource(), 0, random, (i << 4) + 2, (j << 4) + 2, list, k);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, random);
            List<StructurePiece> list2 = start.roadPieces;
            List<StructurePiece> list3 = start.buildingPieces;

            while (!list2.isEmpty() || !list3.isEmpty()) {
                if (list2.isEmpty()) {
                    int l = random.nextInt(list3.size());
                    StructurePiece structurePiece = list3.remove(l);
                    structurePiece.addChildren(start, this.pieces, random);
                } else {
                    int m = random.nextInt(list2.size());
                    StructurePiece structurePiece2 = list2.remove(m);
                    structurePiece2.addChildren(start, this.pieces, random);
                }
            }

            this.findBounds();
            int n = 0;

            for (StructurePiece structurePiece3 : this.pieces) {
                if (!(structurePiece3 instanceof VillagePieces.RoadPiece)) {
                    n++;
                }
            }

            this.valid = n > 2;
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }

        @Override
        public void writeValidityNbt(NbtCompound nbtCompound) {
            super.writeValidityNbt(nbtCompound);
            nbtCompound.putBoolean("Valid", this.valid);
        }

        @Override
        public void readValidityNbt(NbtCompound nbtCompound) {
            super.readValidityNbt(nbtCompound);
            this.valid = nbtCompound.getBoolean("Valid");
        }
    }
}

