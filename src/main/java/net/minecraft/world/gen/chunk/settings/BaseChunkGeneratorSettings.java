package net.minecraft.world.gen.chunk.settings;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BaseChunkGeneratorSettings implements ChunkGeneratorSettings {
    protected int villagesSpacing = 32;
    protected int villagesSeparation = 8;
    protected int monumentsSpacing = 32;
    protected int monumentsSeparation = 5;
    protected int strongholdsDistance = 32;
    protected int strongholdsCount = 128;
    protected int strongholdsSpread = 3;
    protected int templesSpacing = 32;
    protected int templesSeparation = 8;
    protected int oceanRuinSpacing = 16;
    protected int oceanRuinSeparation = 8;
    protected int endCitySpacing = 20;
    protected int endCitySeparation = 11;
    protected int shipwreckSpacing = 16;
    protected int shipwreckSeparation = 8;
    protected int woodlandMansionSpacing = 80;
    protected int woodlandMansionSeparation = 20;
    protected BlockState defaultBlock = Blocks.STONE.defaultState();
    protected BlockState defaultFluid = Blocks.WATER.defaultState();

    @Override
    public int getVillagesSpacing() {
        return this.villagesSpacing;
    }

    @Override
    public int getVillagesSeparation() {
        return this.villagesSeparation;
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
    public int getTemplesSeparation() {
        return this.templesSeparation;
    }

    @Override
    public int getShipwreckSpacing() {
        return this.shipwreckSpacing;
    }

    @Override
    public int getShipwreckSeparation() {
        return this.shipwreckSeparation;
    }

    @Override
    public int getOceanRuinSpacing() {
        return this.oceanRuinSpacing;
    }

    @Override
    public int getOceanRuinSeparation() {
        return this.oceanRuinSeparation;
    }

    @Override
    public int getEndCitySpacing() {
        return this.endCitySpacing;
    }

    @Override
    public int getEndCitySeparation() {
        return this.endCitySeparation;
    }

    @Override
    public int getWoodlandMansionSpacing() {
        return this.woodlandMansionSpacing;
    }

    @Override
    public int getWoodlandMansionSeparation() {
        return this.woodlandMansionSeparation;
    }

    @Override
    public BlockState getDefaultBlock() {
        return this.defaultBlock;
    }

    @Override
    public BlockState getDefaultFluid() {
        return this.defaultFluid;
    }

    public void setDefaultBlock(BlockState blockState) {
        this.defaultBlock = blockState;
    }

    public void setDefaultFluid(BlockState blockState) {
        this.defaultFluid = blockState;
    }
}

