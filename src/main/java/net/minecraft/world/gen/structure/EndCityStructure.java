package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;

public class EndCityStructure extends StructureFeature {
    private int f_59507231 = 20;
    private int f_95610379 = 11;
    private final TheEndChunkGenerator generator;

    public EndCityStructure(TheEndChunkGenerator theEndChunkGenerator) {
        this.generator = theEndChunkGenerator;
    }

    @Override
    public String getName() {
        return "EndCity";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i;
        int l = j;
        if (i < 0) {
            i -= this.f_59507231 - 1;
        }

        if (j < 0) {
            j -= this.f_59507231 - 1;
        }

        int m = i / this.f_59507231;
        int n = j / this.f_59507231;
        Random random = this.world.setRandomSeed(m, n, 10387313);
        m *= this.f_59507231;
        n *= this.f_59507231;
        m += (random.nextInt(this.f_59507231 - this.f_95610379) + random.nextInt(this.f_59507231 - this.f_95610379)) / 2;
        n += (random.nextInt(this.f_59507231 - this.f_95610379) + random.nextInt(this.f_59507231 - this.f_95610379)) / 2;
        i = k;
        j = l;
        return i == m && j == n && this.generator.isIsland(i, j);
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new EndCityStructure.Start(this.world, this.generator, this.random, i, j);
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(World world, TheEndChunkGenerator theEndChunkGenerator, Random random, int i, int j) {
            super(i, j);
            this.generatePieces(world, theEndChunkGenerator, random, i, j);
        }

        private void generatePieces(World world, TheEndChunkGenerator theEndChunkGenerator, Random random, int i, int j) {
            BlockRotation blockRotation = BlockRotation.values()[random.nextInt(BlockRotation.values().length)];
            BlockStateStorage blockStateStorage = new BlockStateStorage();
            theEndChunkGenerator.buildTerrain(i, j, blockStateStorage);
            int k = 5;
            int l = 5;
            if (blockRotation == BlockRotation.CLOCKWISE_90) {
                k = -5;
            } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
                k = -5;
                l = -5;
            } else if (blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
                l = -5;
            }

            int m = blockStateStorage.getTop(7, 7);
            int n = blockStateStorage.getTop(7, 7 + l);
            int o = blockStateStorage.getTop(7 + k, 7);
            int p = blockStateStorage.getTop(7 + k, 7 + l);
            int q = Math.min(Math.min(m, n), Math.min(o, p));
            if (q < 60) {
                this.valid = false;
            } else {
                BlockPos blockPos = new BlockPos(i * 16 + 8, q, j * 16 + 8);
                EndCityPieces.startHouseTower(blockPos, blockRotation, this.pieces, random);
                this.findBounds();
                this.valid = true;
            }
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }

        @Override
        public void writeValidityNbt(NbtCompound nbtCompound) {
            super.writeValidityNbt(nbtCompound);
        }

        @Override
        public void readValidityNbt(NbtCompound nbtCompound) {
            super.readValidityNbt(nbtCompound);
        }
    }
}

