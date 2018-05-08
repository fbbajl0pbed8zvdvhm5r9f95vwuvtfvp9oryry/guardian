package net.minecraft.world.gen.chunk.settings;

import net.minecraft.block.state.BlockState;

public interface ChunkGeneratorSettings {
    int getVillagesSpacing();

    int getMonumentsSpacing();

    int getMonumentsSeparation();

    int getStrongholdsDistance();

    int getStrongholdsCount();

    int getStrongholdsSpread();

    int getTemplesSpacing();

    int getEndCitySeparation();

    int getOceanRuinSpacing();

    int getEndCitySpacing();

    int getWoodlandMansionSpacing();

    BlockState getDefaultBlock();

    BlockState getDefaultFluid();
}

