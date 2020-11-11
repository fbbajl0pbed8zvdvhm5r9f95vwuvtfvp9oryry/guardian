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
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeSource;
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
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new OverworldBiomeSource(l, false, false, registry), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            });
        }
    };
    private static final WorldPreset FLAT = new WorldPreset("flat") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(registry));
        }
    };
    private static final WorldPreset LARGE_BIOMES = new WorldPreset("large_biomes") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new OverworldBiomeSource(l, false, true, registry), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            });
        }
    };
    public static final WorldPreset AMPLIFIED = new WorldPreset("amplified") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new OverworldBiomeSource(l, false, false, registry), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.AMPLIFIED);
            });
        }
    };
    private static final WorldPreset SINGLE_BIOME_SURFACE = new WorldPreset("single_biome_surface") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.PLAINS)), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            });
        }
    };
    private static final WorldPreset SINGLE_BIOME_CAVES = new WorldPreset("single_biome_caves") {
        public WorldGenSettings create(RegistryAccess.RegistryHolder registryHolder, long l, boolean bl, boolean bl2) {
            Registry<Biome> registry = registryHolder.registryOrThrow(Registry.BIOME_REGISTRY);
            Registry<DimensionType> registry2 = registryHolder.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
            Registry<NoiseGeneratorSettings> registry3 = registryHolder.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
            return new WorldGenSettings(l, bl, bl2, WorldGenSettings.withOverworld(DimensionType.defaultDimensions(registry2, registry, registry3, l), () -> {
                return (DimensionType)registry2.getOrThrow(DimensionType.OVERWORLD_CAVES_LOCATION);
            }, this.generator(registry, registry3, l)));
        }

        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.PLAINS)), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.CAVES);
            });
        }
    };
    private static final WorldPreset SINGLE_BIOME_FLOATING_ISLANDS = new WorldPreset("single_biome_floating_islands") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new NoiseBasedChunkGenerator(new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.PLAINS)), l, () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.FLOATING_ISLANDS);
            });
        }
    };
    private static final WorldPreset DEBUG = new WorldPreset("debug_all_block_states") {
        protected ChunkGenerator generator(Registry<Biome> registry, Registry<NoiseGeneratorSettings> registry2, long l) {
            return new DebugLevelSource(registry);
        }
    };
    protected static final List<WorldPreset> PRESETS;
    protected static final Map<Optional<WorldPreset>, PresetEditor> EDITORS;
    private final Component description;

    private WorldPreset(String string) {
        this.description = new TranslatableComponent("generator." + string);
    }

    private static WorldGenSettings fromBuffetSettings(RegistryAccess registryAccess, WorldGenSettings worldGenSettings, WorldPreset worldPreset, Biome biome) {
        BiomeSource biomeSource = new FixedBiomeSource(biome);
        Registry<DimensionType> registry = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<NoiseGeneratorSettings> registry2 = registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        Supplier supplier3;
        if (worldPreset == SINGLE_BIOME_CAVES) {
            supplier3 = () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.CAVES);
            };
        } else if (worldPreset == SINGLE_BIOME_FLOATING_ISLANDS) {
            supplier3 = () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.FLOATING_ISLANDS);
            };
        } else {
            supplier3 = () -> {
                return (NoiseGeneratorSettings)registry2.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            };
        }

        return new WorldGenSettings(worldGenSettings.seed(), worldGenSettings.generateFeatures(), worldGenSettings.generateBonusChest(), WorldGenSettings.withOverworld((Registry)registry, (MappedRegistry)worldGenSettings.dimensions(), new NoiseBasedChunkGenerator(biomeSource, worldGenSettings.seed(), supplier3)));
    }

    private static Biome parseBuffetSettings(RegistryAccess registryAccess, WorldGenSettings worldGenSettings) {
        return (Biome)worldGenSettings.overworld().getBiomeSource().possibleBiomes().stream().findFirst().orElse(registryAccess.registryOrThrow(Registry.BIOME_REGISTRY).getOrThrow(Biomes.PLAINS));
    }

    public static Optional<WorldPreset> of(WorldGenSettings worldGenSettings) {
        ChunkGenerator chunkGenerator = worldGenSettings.overworld();
        if (chunkGenerator instanceof FlatLevelSource) {
            return Optional.of(FLAT);
        } else {
            return chunkGenerator instanceof DebugLevelSource ? Optional.of(DEBUG) : Optional.empty();
        }
    }

    public Component description() {
        return this.description;
    }

    public WorldGenSettings create(RegistryAccess.RegistryHolder registryHolder, long l, boolean bl, boolean bl2) {
        Registry<Biome> registry = registryHolder.registryOrThrow(Registry.BIOME_REGISTRY);
        Registry<DimensionType> registry2 = registryHolder.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<NoiseGeneratorSettings> registry3 = registryHolder.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        return new WorldGenSettings(l, bl, bl2, WorldGenSettings.withOverworld((Registry)registry2, (MappedRegistry)DimensionType.defaultDimensions(registry2, registry, registry3, l), this.generator(registry, registry3, l)));
    }

    protected abstract ChunkGenerator generator(Registry<Biome> var1, Registry<NoiseGeneratorSettings> var2, long var3);

    public static boolean isVisibleByDefault(WorldPreset worldPreset) {
        return worldPreset != DEBUG;
    }

    static {
        PRESETS = Lists.newArrayList((Object[])(NORMAL, FLAT, LARGE_BIOMES, AMPLIFIED, SINGLE_BIOME_SURFACE, SINGLE_BIOME_CAVES, SINGLE_BIOME_FLOATING_ISLANDS, DEBUG));
        EDITORS = ImmutableMap.of(Optional.of(FLAT), (createWorldScreen, worldGenSettings) -> {
            ChunkGenerator chunkGenerator = worldGenSettings.overworld();
            return new CreateFlatWorldScreen(createWorldScreen, (flatLevelGeneratorSettings) -> {
                createWorldScreen.worldGenSettingsComponent.updateSettings(new WorldGenSettings(worldGenSettings.seed(), worldGenSettings.generateFeatures(), worldGenSettings.generateBonusChest(), WorldGenSettings.withOverworld((Registry)createWorldScreen.worldGenSettingsComponent.registryHolder().registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY), (MappedRegistry)worldGenSettings.dimensions(), new FlatLevelSource(flatLevelGeneratorSettings))));
            }, chunkGenerator instanceof FlatLevelSource ? ((FlatLevelSource)chunkGenerator).settings() : FlatLevelGeneratorSettings.getDefault(createWorldScreen.worldGenSettingsComponent.registryHolder().registryOrThrow(Registry.BIOME_REGISTRY)));
        }, Optional.of(SINGLE_BIOME_SURFACE), (createWorldScreen, worldGenSettings) -> {
            return new CreateBuffetWorldScreen(createWorldScreen, createWorldScreen.worldGenSettingsComponent.registryHolder(), (biome) -> {
                createWorldScreen.worldGenSettingsComponent.updateSettings(fromBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings, SINGLE_BIOME_SURFACE, biome));
            }, parseBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings));
        }, Optional.of(SINGLE_BIOME_CAVES), (createWorldScreen, worldGenSettings) -> {
            return new CreateBuffetWorldScreen(createWorldScreen, createWorldScreen.worldGenSettingsComponent.registryHolder(), (biome) -> {
                createWorldScreen.worldGenSettingsComponent.updateSettings(fromBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings, SINGLE_BIOME_CAVES, biome));
            }, parseBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings));
        }, Optional.of(SINGLE_BIOME_FLOATING_ISLANDS), (createWorldScreen, worldGenSettings) -> {
            return new CreateBuffetWorldScreen(createWorldScreen, createWorldScreen.worldGenSettingsComponent.registryHolder(), (biome) -> {
                createWorldScreen.worldGenSettingsComponent.updateSettings(fromBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings, SINGLE_BIOME_FLOATING_ISLANDS, biome));
            }, parseBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings));
        });
    }

    @Environment(EnvType.CLIENT)
    public interface PresetEditor {
        Screen createEditScreen(CreateWorldScreen var1, WorldGenSettings var2);
    }
}

