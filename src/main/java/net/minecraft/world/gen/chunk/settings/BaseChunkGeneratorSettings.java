package net.minecraft.world.gen.chunk.settings;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BaseChunkGeneratorSettings {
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

    public int m_07129765() {
        return this.villagesSpacing;
    }

    public int m_57222688() {
        return this.villagesSeparation;
    }

    public int m_61499269() {
        return this.monumentsSpacing;
    }

    public int m_76352559() {
        return this.monumentsSeparation;
    }

    public int m_78694044() {
        return this.strongholdsDistance;
    }

    public int m_02784247() {
        return this.strongholdsCount;
    }

    public int m_42991200() {
        return this.strongholdsSpread;
    }

    public int m_01065136() {
        return this.templesSpacing;
    }

    public int m_95480485() {
        return this.templesSeparation;
    }

    public int m_84865352() {
        return this.shipwreckSpacing;
    }

    public int m_17445735() {
        return this.shipwreckSeparation;
    }

    public int m_51504486() {
        return this.oceanRuinSpacing;
    }

    public int m_49282823() {
        return this.oceanRuinSeparation;
    }

    public int m_30003513() {
        return this.endCitySpacing;
    }

    public int m_53348298() {
        return this.endCitySeparation;
    }

    public int m_04779783() {
        return this.woodlandMansionSpacing;
    }

    public int m_23102647() {
        return this.woodlandMansionSeparation;
    }

    public BlockState getDefaultBlock() {
        return this.defaultBlock;
    }

    public BlockState getDefaultFluid() {
        return this.defaultFluid;
    }

    public void setDefaultBlock(BlockState blockState) {
        this.defaultBlock = blockState;
    }

    public void setDefaultFluid(BlockState blockState) {
        this.defaultFluid = blockState;
    }

    public int m_69170476() {
        return 0;
    }

    public int m_60442598() {
        return 256;
    }
}

