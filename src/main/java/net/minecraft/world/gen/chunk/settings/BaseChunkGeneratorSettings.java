package net.minecraft.world.gen.chunk.settings;

public class BaseChunkGeneratorSettings implements ChunkGeneratorSettings {
    protected int villagesSpacing = 32;
    protected int monumentsSpacing = 32;
    protected int monumentsSeparation = 5;
    protected int strongholdsDistance = 32;
    protected int strongholdsCount = 128;
    protected int strongholdsSpread = 3;
    protected int templesSpacing = 32;
    protected int oceanRuinSpacing = 16;
    protected int endCitySpacing = 20;
    protected int endCitySeparation = 15;
    protected int woodlandMansionSpacing = 80;

    @Override
    public int getVillagesSpacing() {
        return this.villagesSpacing;
    }

    @Override
    public int getMonumentsSpacing() {
        return this.monumentsSpacing;
    }

    @Override
    public int getMonumentsSeparation() {
        return this.monumentsSeparation;
    }

    @Override
    public int getStrongholdsDistance() {
        return this.strongholdsDistance;
    }

    @Override
    public int getStrongholdsCount() {
        return this.strongholdsCount;
    }

    @Override
    public int getStrongholdsSpread() {
        return this.strongholdsSpread;
    }

    @Override
    public int getTemplesSpacing() {
        return this.templesSpacing;
    }

    @Override
    public int getEndCitySeparation() {
        return this.endCitySeparation;
    }

    @Override
    public int getOceanRuinSpacing() {
        return this.oceanRuinSpacing;
    }

    @Override
    public int getEndCitySpacing() {
        return this.endCitySpacing;
    }

    @Override
    public int getWoodlandMansionSpacing() {
        return this.woodlandMansionSpacing;
    }
}

