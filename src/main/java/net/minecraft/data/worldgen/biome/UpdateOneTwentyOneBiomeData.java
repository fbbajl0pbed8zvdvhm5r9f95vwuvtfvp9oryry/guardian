package net.minecraft.data.worldgen.biome;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class UpdateOneTwentyOneBiomeData {
    public static void bootstrap(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> holderGetter = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> holderGetter2 = context.lookup(Registries.CONFIGURED_CARVER);
        MobSpawnSettings.SpawnerData spawnerData = new MobSpawnSettings.SpawnerData(EntityType.BOGGED, 50, 4, 4);
        context.register(
            Biomes.MANGROVE_SWAMP, OverworldBiomes.mangroveSwamp(holderGetter, holderGetter2, builder -> builder.addSpawn(MobCategory.MONSTER, spawnerData))
        );
        context.register(Biomes.SWAMP, OverworldBiomes.swamp(holderGetter, holderGetter2, builder -> builder.addSpawn(MobCategory.MONSTER, spawnerData)));
    }
}

