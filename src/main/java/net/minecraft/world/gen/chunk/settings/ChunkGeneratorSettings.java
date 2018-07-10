package net.minecraft.world.gen.chunk.settings;

import net.minecraft.block.state.BlockState;

public interface ChunkGeneratorSettings {
    int getVillagesSpacing();

    int getVillagesSeparation();

    int getMonumentsSpacing();

    int getMonumentsSeparation();

    int getStrongholdsDistance();

    int getStrongholdsCount();

    int getStrongholdsSpread();

    int getTemplesSpacing();

    int getTemplesSeparation();

    int getShipwreckSpacing();

    int getShipwreckSeparation();

    int getOceanRuinSpacing();

    int getOceanRuinSeparation();

    int getEndCitySpacing();

    int getEndCitySeparation();

    int getWoodlandMansionSpacing();

    int getWoodlandMansionSeparation();

    BlockState getDefaultBlock();

    BlockState getDefaultFluid();
}

