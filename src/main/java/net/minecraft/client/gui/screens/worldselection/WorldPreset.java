package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.CreateFlatWorldScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

@Environment(EnvType.CLIENT)
public abstract class WorldPreset {
    public static final WorldPreset NORMAL = new WorldPreset("default") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return WorldGenSettings.makeDefaultOverworld(registry, seed);
        }
    };
    private static final WorldPreset FLAT = new WorldPreset("flat") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(registry.registryOrThrow(Registry.BIOME_REGISTRY)));
        }
    };
    public static final WorldPreset LARGE_BIOMES = new WorldPreset("large_biomes") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return WorldGenSettings.makeOverworld(registry, seed, NoiseGeneratorSettings.LARGE_BIOMES);
        }
    };
    public static final WorldPreset AMPLIFIED = new WorldPreset("amplified") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return WorldGenSettings.makeOverworld(registry, seed, NoiseGeneratorSettings.AMPLIFIED);
        }
    };
    private static final WorldPreset SINGLE_BIOME_SURFACE = new WorldPreset("single_biome_surface") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return WorldPreset.fixedBiomeGenerator(registry, seed, NoiseGeneratorSettings.OVERWORLD);
        }
    };
    private static final WorldPreset DEBUG = new WorldPreset("debug_all_block_states") {
        @Override
        protected ChunkGenerator generator(RegistryAccess registry, long seed) {
            return new DebugLevelSource(registry.registryOrThrow(Registry.BIOME_REGISTRY));
        }
    };
    protected static final List<WorldPreset> PRESETS = Lists.newArrayList(NORMAL, FLAT, LARGE_BIOMES, AMPLIFIED, SINGLE_BIOME_SURFACE, DEBUG);
    protected static final Map<Optional<WorldPreset>, WorldPreset.PresetEditor> EDITORS = ImmutableMap.of(
        Optional.of(FLAT),
        (createWorldScreen, worldGenSettings) -> {
            ChunkGenerator chunkGenerator = worldGenSettings.overworld();
            return new CreateFlatWorldScreen(
                createWorldScreen,
                flatLevelGeneratorSettings -> createWorldScreen.worldGenSettingsComponent
                    .updateSettings(
                        new WorldGenSettings(
                            worldGenSettings.seed(),
                            worldGenSettings.generateFeatures(),
                            worldGenSettings.generateBonusChest(),
                            WorldGenSettings.withOverworld(
                                createWorldScreen.worldGenSettingsComponent.registryHolder().registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                                worldGenSettings.dimensions(),
                                new FlatLevelSource(flatLevelGeneratorSettings)
                            )
                        )
                    ),
                chunkGenerator instanceof FlatLevelSource
                    ? ((FlatLevelSource)chunkGenerator).settings()
                    : FlatLevelGeneratorSettings.getDefault(
                        createWorldScreen.worldGenSettingsComponent.registryHolder().registryOrThrow(Registry.BIOME_REGISTRY)
                    )
            );
        },
        Optional.of(SINGLE_BIOME_SURFACE),
        (createWorldScreen, worldGenSettings) -> new CreateBuffetWorldScreen(
            createWorldScreen,
            createWorldScreen.worldGenSettingsComponent.registryHolder(),
            biome -> createWorldScreen.worldGenSettingsComponent
                .updateSettings(fromBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings, SINGLE_BIOME_SURFACE, biome)),
            parseBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings)
        )
    );
    private final Component description;

    static NoiseBasedChunkGenerator fixedBiomeGenerator(RegistryAccess registryAccess, long l, ResourceKey<NoiseGeneratorSettings> resourceKey) {
        return new NoiseBasedChunkGenerator(
            registryAccess.registryOrThrow(Registry.NOISE_REGISTRY),
            new FixedBiomeSource(registryAccess.registryOrThrow(Registry.BIOME_REGISTRY).getOrThrow(Biomes.PLAINS)),
            l,
            () -> registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY).getOrThrow(resourceKey)
        );
    }

    WorldPreset(String description) {
        this.description = new TranslatableComponent("generator." + description);
    }

    private static WorldGenSettings fromBuffetSettings(RegistryAccess registryAccess, WorldGenSettings settings, WorldPreset preset, Biome biome) {
        BiomeSource biomeSource = new FixedBiomeSource(biome);
        Registry<DimensionType> registry = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<NoiseGeneratorSettings> registry2 = registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        Supplier<NoiseGeneratorSettings> supplier = () -> registry2.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
        return new WorldGenSettings(
            settings.seed(),
            settings.generateFeatures(),
            settings.generateBonusChest(),
            WorldGenSettings.withOverworld(
                registry,
                settings.dimensions(),
                new NoiseBasedChunkGenerator(registryAccess.registryOrThrow(Registry.NOISE_REGISTRY), biomeSource, settings.seed(), supplier)
            )
        );
    }

    private static Biome parseBuffetSettings(RegistryAccess registryAccess, WorldGenSettings settings) {
        return settings.overworld()
            .getBiomeSource()
            .possibleBiomes()
            .stream()
            .findFirst()
            .orElse(registryAccess.registryOrThrow(Registry.BIOME_REGISTRY).getOrThrow(Biomes.PLAINS));
    }

    public static Optional<WorldPreset> of(WorldGenSettings settings) {
        ChunkGenerator chunkGenerator = settings.overworld();
        if (chunkGenerator instanceof FlatLevelSource) {
            return Optional.of(FLAT);
        } else {
            return chunkGenerator instanceof DebugLevelSource ? Optional.of(DEBUG) : Optional.empty();
        }
    }

    public Component description() {
        return this.description;
    }

    public WorldGenSettings create(RegistryAccess.RegistryHolder registryHolder, long seed, boolean generateFeatures, boolean generateBonusChest) {
        return new WorldGenSettings(
            seed,
            generateFeatures,
            generateBonusChest,
            WorldGenSettings.withOverworld(
                registryHolder.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                DimensionType.defaultDimensions(registryHolder, seed),
                this.generator(registryHolder, seed)
            )
        );
    }

    protected abstract ChunkGenerator generator(RegistryAccess registry, long seed);

    public static boolean isVisibleByDefault(WorldPreset preset) {
        return preset != DEBUG;
    }

    @Environment(EnvType.CLIENT)
    public interface PresetEditor {
        Screen createEditScreen(CreateWorldScreen createWorldScreen, WorldGenSettings settings);
    }
}

