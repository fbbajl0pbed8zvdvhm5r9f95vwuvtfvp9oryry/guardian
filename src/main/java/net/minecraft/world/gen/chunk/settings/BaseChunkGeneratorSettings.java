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

    public int m_9388083() {
        return this.villagesSpacing;
    }

    public int m_3890953() {
        return this.villagesSeparation;
    }

    public int m_9519581() {
        return this.monumentsSpacing;
    }

    public int m_1405291() {
        return this.monumentsSeparation;
    }

    public int m_9063838() {
        return this.strongholdsDistance;
    }

    public int m_6207858() {
        return this.strongholdsCount;
    }

    public int m_2306449() {
        return this.strongholdsSpread;
    }

    public int m_9321058() {
        return this.templesSpacing;
    }

    public int m_5008134() {
        return this.templesSeparation;
    }

    public int m_0757597() {
        return this.shipwreckSpacing;
    }

    public int m_6896854() {
        return this.shipwreckSeparation;
    }

    public int m_5520565() {
        return this.oceanRuinSpacing;
    }

    public int m_6233763() {
        return this.oceanRuinSeparation;
    }

    public int m_1322143() {
        return this.endCitySpacing;
    }

    public int m_6470926() {
        return this.endCitySeparation;
    }

    public int m_5644682() {
        return this.woodlandMansionSpacing;
    }

    public int m_9305832() {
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

    public int m_3744952() {
        return 0;
    }

    public int m_7421538() {
        return 256;
    }
}

