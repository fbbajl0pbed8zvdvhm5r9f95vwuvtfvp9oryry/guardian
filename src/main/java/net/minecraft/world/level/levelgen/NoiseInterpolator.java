package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

public class NoiseInterpolator {
    private double[][] slice0;
    private double[][] slice1;
    private final int cellCountY;
    private final int cellCountZ;
    private final int cellNoiseMinY;
    private final NoiseInterpolator.NoiseColumnFiller noiseColumnFiller;
    private double noise000;
    private double noise001;
    private double noise100;
    private double noise101;
    private double noise010;
    private double noise011;
    private double noise110;
    private double noise111;
    private double valueXZ00;
    private double valueXZ10;
    private double valueXZ01;
    private double valueXZ11;
    private double valueZ0;
    private double valueZ1;
    private final int firstCellXInChunk;
    private final int firstCellZInChunk;

    public NoiseInterpolator(
        int cellCountX, int cellCountY, int cellCountZ, ChunkPos chunkPos, int cellNoiseMinY, NoiseInterpolator.NoiseColumnFiller noiseColumnFiller
    ) {
        this.cellCountY = cellCountY;
        this.cellCountZ = cellCountZ;
        this.cellNoiseMinY = cellNoiseMinY;
        this.noiseColumnFiller = noiseColumnFiller;
        this.slice0 = allocateSlice(cellCountY, cellCountZ);
        this.slice1 = allocateSlice(cellCountY, cellCountZ);
        this.firstCellXInChunk = chunkPos.x * cellCountX;
        this.firstCellZInChunk = chunkPos.z * cellCountZ;
    }

    private static double[][] allocateSlice(int y, int z) {
        int i = z + 1;
        int j = y + 1;
        double[][] ds = new double[i][j];

        for (int k = 0; k < i; k++) {
            ds[k] = new double[j];
        }

        return ds;
    }

    public void initializeForFirstCellX() {
        this.fillSlice(this.slice0, this.firstCellXInChunk);
    }

    public void advanceCellX(int x) {
        this.fillSlice(this.slice1, this.firstCellXInChunk + x + 1);
    }

    private void fillSlice(double[][] ds, int i) {
        for (int j = 0; j < this.cellCountZ + 1; j++) {
            int k = this.firstCellZInChunk + j;
            this.noiseColumnFiller.fillNoiseColumn(ds[j], i, k, this.cellNoiseMinY, this.cellCountY);
        }
    }

    public void selectCellYZ(int y, int z) {
        this.noise000 = this.slice0[z][y];
        this.noise001 = this.slice0[z + 1][y];
        this.noise100 = this.slice1[z][y];
        this.noise101 = this.slice1[z + 1][y];
        this.noise010 = this.slice0[z][y + 1];
        this.noise011 = this.slice0[z + 1][y + 1];
        this.noise110 = this.slice1[z][y + 1];
        this.noise111 = this.slice1[z + 1][y + 1];
    }

    public void updateForY(double y) {
        this.valueXZ00 = Mth.lerp(y, this.noise000, this.noise010);
        this.valueXZ10 = Mth.lerp(y, this.noise100, this.noise110);
        this.valueXZ01 = Mth.lerp(y, this.noise001, this.noise011);
        this.valueXZ11 = Mth.lerp(y, this.noise101, this.noise111);
    }

    public void updateForX(double x) {
        this.valueZ0 = Mth.lerp(x, this.valueXZ00, this.valueXZ10);
        this.valueZ1 = Mth.lerp(x, this.valueXZ01, this.valueXZ11);
    }

    public double calculateValue(double value) {
        return Mth.lerp(value, this.valueZ0, this.valueZ1);
    }

    public void swapSlices() {
        double[][] ds = this.slice0;
        this.slice0 = this.slice1;
        this.slice1 = ds;
    }

    @FunctionalInterface
    public interface NoiseColumnFiller {
        void fillNoiseColumn(double[] ds, int i, int j, int k, int l);
    }
}

