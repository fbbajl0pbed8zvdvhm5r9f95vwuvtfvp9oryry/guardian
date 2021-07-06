package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

/**
 * An abstraction for the "perlerp" (itself a portmanteau of "perlin", from Perlin noise, and "lerp", indicating linear interpolation) function used in Minecraft's noise generation.
 * Tri-linear interpolation avoids sampling noise at each position, and instead samples cell corners, and linearly interpolates values between said corners. This manages said interpolation, in a way friendly to iteration to avoid unnecessary computations.
 */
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

    private static double[][] allocateSlice(int cellCountY, int cellCountZ) {
        int i = cellCountZ + 1;
        int j = cellCountY + 1;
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

    private void fillSlice(double[][] cell, int cellX) {
        for (int i = 0; i < this.cellCountZ + 1; i++) {
            int j = this.firstCellZInChunk + i;
            this.noiseColumnFiller.fillNoiseColumn(cell[i], cellX, j, this.cellNoiseMinY, this.cellCountY);
        }
    }

    public void selectCellYZ(int cellX, int cellZ) {
        this.noise000 = this.slice0[cellZ][cellX];
        this.noise001 = this.slice0[cellZ + 1][cellX];
        this.noise100 = this.slice1[cellZ][cellX];
        this.noise101 = this.slice1[cellZ + 1][cellX];
        this.noise010 = this.slice0[cellZ][cellX + 1];
        this.noise011 = this.slice0[cellZ + 1][cellX + 1];
        this.noise110 = this.slice1[cellZ][cellX + 1];
        this.noise111 = this.slice1[cellZ + 1][cellX + 1];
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
        void fillNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY);
    }
}

