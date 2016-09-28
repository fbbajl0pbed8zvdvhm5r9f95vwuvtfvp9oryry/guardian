package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;

public class EndCityStructure extends StructureFeature {
    private final int f_59507231 = 20;
    private final int f_95610379 = 11;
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
            i -= 19;
        }

        if (j < 0) {
            j -= 19;
        }

        int m = i / 20;
        int n = j / 20;
        Random random = this.world.setRandomSeed(m, n, 10387313);
        m *= 20;
        n *= 20;
        m += (random.nextInt(9) + random.nextInt(9)) / 2;
        n += (random.nextInt(9) + random.nextInt(9)) / 2;
        i = k;
        j = l;
        if (i == m && j == n && this.generator.isIsland(i, j)) {
            int o = getY(i, j, this.generator);
            return o >= 60;
        } else {
            return false;
        }
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new EndCityStructure.Start(this.world, this.generator, this.random, i, j);
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        this.world = world;
        return findNearestPosition(world, this, blockPos, 20, 11, 10387313, true, 100, bl);
    }

    private static int getY(int i, int j, TheEndChunkGenerator theEndChunkGenerator) {
        Random random = new Random(i + j * 10387313);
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
        return Math.min(Math.min(m, n), Math.min(o, p));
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
            Random random2 = new Random(i + j * 10387313);
            BlockRotation blockRotation = BlockRotation.values()[random2.nextInt(BlockRotation.values().length)];
            int k = EndCityStructure.getY(i, j, theEndChunkGenerator);
            if (k < 60) {
                this.valid = false;
            } else {
                BlockPos blockPos = new BlockPos(i * 16 + 8, k, j * 16 + 8);
                EndCityPieces.startHouseTower(world.getStorage().getStructureManager(), blockPos, blockRotation, this.pieces, random);
                this.findBounds();
                this.valid = true;
            }
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }
    }
}

