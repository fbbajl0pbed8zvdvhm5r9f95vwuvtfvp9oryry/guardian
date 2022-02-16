package net.minecraft.world.level.levelgen;

import java.util.List;
import net.minecraft.world.level.biome.Climate;

public record NoiseRouter(DensityFunction barrierNoise, DensityFunction fluidLevelFloodednessNoise, DensityFunction fluidLevelSpreadNoise, DensityFunction lavaNoise, PositionalRandomFactory aquiferPositionalRandomFactory, PositionalRandomFactory oreVeinsPositionalRandomFactory, DensityFunction temperature, DensityFunction humidity, DensityFunction continentalness, DensityFunction erosion, DensityFunction depth, DensityFunction weirdness, DensityFunction initialDensityNoJaggedness, DensityFunction fullNoise, DensityFunction veinToggle, DensityFunction veinRidged, DensityFunction veinGap, List<Climate.ParameterPoint> spawnTarget) {
    public NoiseRouter(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, DensityFunction densityFunction4, PositionalRandomFactory positionalRandomFactory, PositionalRandomFactory positionalRandomFactory2, DensityFunction densityFunction5, DensityFunction densityFunction6, DensityFunction densityFunction7, DensityFunction densityFunction8, DensityFunction densityFunction9, DensityFunction densityFunction10, DensityFunction densityFunction11, DensityFunction densityFunction12, DensityFunction densityFunction13, DensityFunction densityFunction14, DensityFunction densityFunction15, List<Climate.ParameterPoint> list) {
        this.barrierNoise = densityFunction;
        this.fluidLevelFloodednessNoise = densityFunction2;
        this.fluidLevelSpreadNoise = densityFunction3;
        this.lavaNoise = densityFunction4;
        this.aquiferPositionalRandomFactory = positionalRandomFactory;
        this.oreVeinsPositionalRandomFactory = positionalRandomFactory2;
        this.temperature = densityFunction5;
        this.humidity = densityFunction6;
        this.continentalness = densityFunction7;
        this.erosion = densityFunction8;
        this.depth = densityFunction9;
        this.weirdness = densityFunction10;
        this.initialDensityNoJaggedness = densityFunction11;
        this.fullNoise = densityFunction12;
        this.veinToggle = densityFunction13;
        this.veinRidged = densityFunction14;
        this.veinGap = densityFunction15;
        this.spawnTarget = list;
    }

    public DensityFunction barrierNoise() {
        return this.barrierNoise;
    }

    public DensityFunction fluidLevelFloodednessNoise() {
        return this.fluidLevelFloodednessNoise;
    }

    public DensityFunction fluidLevelSpreadNoise() {
        return this.fluidLevelSpreadNoise;
    }

    public DensityFunction lavaNoise() {
        return this.lavaNoise;
    }

    public PositionalRandomFactory aquiferPositionalRandomFactory() {
        return this.aquiferPositionalRandomFactory;
    }

    public PositionalRandomFactory oreVeinsPositionalRandomFactory() {
        return this.oreVeinsPositionalRandomFactory;
    }

    public DensityFunction temperature() {
        return this.temperature;
    }

    public DensityFunction humidity() {
        return this.humidity;
    }

    public DensityFunction continentalness() {
        return this.continentalness;
    }

    public DensityFunction erosion() {
        return this.erosion;
    }

    public DensityFunction depth() {
        return this.depth;
    }

    public DensityFunction weirdness() {
        return this.weirdness;
    }

    public DensityFunction initialDensityNoJaggedness() {
        return this.initialDensityNoJaggedness;
    }

    public DensityFunction fullNoise() {
        return this.fullNoise;
    }

    public DensityFunction veinToggle() {
        return this.veinToggle;
    }

    public DensityFunction veinRidged() {
        return this.veinRidged;
    }

    public DensityFunction veinGap() {
        return this.veinGap;
    }

    public List<Climate.ParameterPoint> spawnTarget() {
        return this.spawnTarget;
    }
}

