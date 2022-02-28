package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.CreateFlatWorldScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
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
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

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
            Registry<Biome> registry2 = registry.registryOrThrow(Registry.BIOME_REGISTRY);
            Registry<StructureSet> registry3 = registry.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY);
            return new FlatLevelSource(registry3, FlatLevelGeneratorSettings.getDefault(registry2, registry3));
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
            return new DebugLevelSource(registry.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY), registry.registryOrThrow(Registry.BIOME_REGISTRY));
        }
    };
    protected static final List<WorldPreset> PRESETS = Lists.newArrayList(NORMAL, FLAT, LARGE_BIOMES, AMPLIFIED, SINGLE_BIOME_SURFACE, DEBUG);
    protected static final Map<Optional<WorldPreset>, WorldPreset.PresetEditor> EDITORS = ImmutableMap.of(
        Optional.of(FLAT),
        (preset, editor) -> {
            ChunkGenerator chunkGenerator = editor.overworld();
            RegistryAccess registryAccess = preset.worldGenSettingsComponent.registryHolder();
            Registry<Biome> registry = registryAccess.registryOrThrow(Registry.BIOME_REGISTRY);
            Registry<StructureSet> registry2 = registryAccess.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY);
            Registry<DimensionType> registry3 = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
            return new CreateFlatWorldScreen(
                preset,
                flatLevelGeneratorSettings -> preset.worldGenSettingsComponent
                    .updateSettings(
                        new WorldGenSettings(
                            editor.seed(),
                            editor.generateFeatures(),
                            editor.generateBonusChest(),
                            WorldGenSettings.withOverworld(registry3, editor.dimensions(), new FlatLevelSource(registry2, flatLevelGeneratorSettings))
                        )
                    ),
                chunkGenerator instanceof FlatLevelSource
                    ? ((FlatLevelSource)chunkGenerator).settings()
                    : FlatLevelGeneratorSettings.getDefault(registry, registry2)
            );
        },
        Optional.of(SINGLE_BIOME_SURFACE),
        (createWorldScreen, worldGenSettings) -> new CreateBuffetWorldScreen(
            createWorldScreen,
            createWorldScreen.worldGenSettingsComponent.registryHolder(),
            holder -> createWorldScreen.worldGenSettingsComponent
                .updateSettings(fromBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings, holder)),
            parseBuffetSettings(createWorldScreen.worldGenSettingsComponent.registryHolder(), worldGenSettings)
        )
    );
    private final Component description;

    static NoiseBasedChunkGenerator fixedBiomeGenerator(RegistryAccess access, long seed, ResourceKey<NoiseGeneratorSettings> settings) {
        Registry<Biome> registry = access.registryOrThrow(Registry.BIOME_REGISTRY);
        Registry<StructureSet> registry2 = access.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY);
        Registry<NormalNoise.NoiseParameters> registry3 = access.registryOrThrow(Registry.NOISE_REGISTRY);
        Registry<NoiseGeneratorSettings> registry4 = access.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        return new NoiseBasedChunkGenerator(
            registry2, registry3, new FixedBiomeSource(registry.getOrCreateHolder(Biomes.PLAINS)), seed, registry4.getOrCreateHolder(settings)
        );
    }

    WorldPreset(String description) {
        this.description = new TranslatableComponent("generator." + description);
    }

    private static WorldGenSettings fromBuffetSettings(RegistryAccess registryAccess, WorldGenSettings settings, Holder<Biome> biome) {
        BiomeSource biomeSource = new FixedBiomeSource(biome);
        Registry<DimensionType> registry = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<StructureSet> registry2 = registryAccess.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY);
        Registry<NoiseGeneratorSettings> registry3 = registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        Holder<NoiseGeneratorSettings> holder = registry3.getOrCreateHolder(NoiseGeneratorSettings.OVERWORLD);
        return new WorldGenSettings(
            settings.seed(),
            settings.generateFeatures(),
            settings.generateBonusChest(),
            WorldGenSettings.withOverworld(
                registry,
                settings.dimensions(),
                new NoiseBasedChunkGenerator(registry2, registryAccess.registryOrThrow(Registry.NOISE_REGISTRY), biomeSource, settings.seed(), holder)
            )
        );
    }

    private static Holder<Biome> parseBuffetSettings(RegistryAccess registryAccess, WorldGenSettings settings) {
        return settings.overworld()
            .getBiomeSource()
            .possibleBiomes()
            .stream()
            .findFirst()
            .orElse(registryAccess.registryOrThrow(Registry.BIOME_REGISTRY).getOrCreateHolder(Biomes.PLAINS));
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

    public WorldGenSettings create(RegistryAccess registryAccess, long seed, boolean generateFeatures, boolean generateBonusChest) {
        return new WorldGenSettings(
            seed,
            generateFeatures,
            generateBonusChest,
            WorldGenSettings.withOverworld(
                registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                DimensionType.defaultDimensions(registryAccess, seed),
                this.generator(registryAccess, seed)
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

