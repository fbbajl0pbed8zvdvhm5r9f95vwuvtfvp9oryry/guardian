package net.minecraft.world.level.levelgen;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;

public final class NoiseGeneratorSettings {
    public static final Codec<NoiseGeneratorSettings> DIRECT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                StructureSettings.CODEC.fieldOf("structures").forGetter(NoiseGeneratorSettings::structureSettings),
                NoiseSettings.CODEC.fieldOf("noise").forGetter(NoiseGeneratorSettings::noiseSettings),
                BlockState.CODEC.fieldOf("default_block").forGetter(NoiseGeneratorSettings::getDefaultBlock),
                BlockState.CODEC.fieldOf("default_fluid").forGetter(NoiseGeneratorSettings::getDefaultFluid),
                Codec.INT.fieldOf("bedrock_roof_position").forGetter(NoiseGeneratorSettings::getBedrockRoofPosition),
                Codec.INT.fieldOf("bedrock_floor_position").forGetter(NoiseGeneratorSettings::getBedrockFloorPosition),
                Codec.INT.fieldOf("sea_level").forGetter(NoiseGeneratorSettings::seaLevel),
                Codec.INT.fieldOf("min_surface_level").forGetter(NoiseGeneratorSettings::getMinSurfaceLevel),
                Codec.BOOL.fieldOf("disable_mob_generation").forGetter(NoiseGeneratorSettings::disableMobGeneration),
                Codec.BOOL.fieldOf("aquifers_enabled").forGetter(NoiseGeneratorSettings::isAquifersEnabled),
                Codec.BOOL.fieldOf("noise_caves_enabled").forGetter(NoiseGeneratorSettings::isNoiseCavesEnabled),
                Codec.BOOL.fieldOf("deepslate_enabled").forGetter(NoiseGeneratorSettings::isDeepslateEnabled),
                Codec.BOOL.fieldOf("ore_veins_enabled").forGetter(NoiseGeneratorSettings::isOreVeinsEnabled),
                Codec.BOOL.fieldOf("noodle_caves_enabled").forGetter(NoiseGeneratorSettings::isOreVeinsEnabled)
            )
            .apply(instance, NoiseGeneratorSettings::new)
    );
    public static final Codec<Supplier<NoiseGeneratorSettings>> CODEC = RegistryFileCodec.create(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, DIRECT_CODEC);
    private final StructureSettings structureSettings;
    private final NoiseSettings noiseSettings;
    private final BlockState defaultBlock;
    private final BlockState defaultFluid;
    private final int bedrockRoofPosition;
    private final int bedrockFloorPosition;
    private final int seaLevel;
    private final int minSurfaceLevel;
    private final boolean disableMobGeneration;
    private final boolean aquifersEnabled;
    private final boolean noiseCavesEnabled;
    private final boolean deepslateEnabled;
    private final boolean oreVeinsEnabled;
    private final boolean noodleCavesEnabled;
    public static final ResourceKey<NoiseGeneratorSettings> OVERWORLD = ResourceKey.create(
        Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("overworld")
    );
    public static final ResourceKey<NoiseGeneratorSettings> AMPLIFIED = ResourceKey.create(
        Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("amplified")
    );
    public static final ResourceKey<NoiseGeneratorSettings> NETHER = ResourceKey.create(
        Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("nether")
    );
    public static final ResourceKey<NoiseGeneratorSettings> END = ResourceKey.create(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("end"));
    public static final ResourceKey<NoiseGeneratorSettings> CAVES = ResourceKey.create(
        Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("caves")
    );
    public static final ResourceKey<NoiseGeneratorSettings> FLOATING_ISLANDS = ResourceKey.create(
        Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, new ResourceLocation("floating_islands")
    );
    private static final NoiseGeneratorSettings BUILTIN_OVERWORLD = register(OVERWORLD, overworld(new StructureSettings(true), false));

    private NoiseGeneratorSettings(
        StructureSettings structureSettings,
        NoiseSettings noiseSettings,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int bedrockRoofPosition,
        int bedrockFloorPosition,
        int seaLevel,
        int minSurfaceLevel,
        boolean disableMobGeneration,
        boolean aquifersEnabled,
        boolean noiseCavesEnabled,
        boolean deepslateEnabled,
        boolean oreVeinsEnabled,
        boolean noodleCavesEnabled
    ) {
        this.structureSettings = structureSettings;
        this.noiseSettings = noiseSettings;
        this.defaultBlock = defaultBlock;
        this.defaultFluid = defaultFluid;
        this.bedrockRoofPosition = bedrockRoofPosition;
        this.bedrockFloorPosition = bedrockFloorPosition;
        this.seaLevel = seaLevel;
        this.minSurfaceLevel = minSurfaceLevel;
        this.disableMobGeneration = disableMobGeneration;
        this.aquifersEnabled = aquifersEnabled;
        this.noiseCavesEnabled = noiseCavesEnabled;
        this.deepslateEnabled = deepslateEnabled;
        this.oreVeinsEnabled = oreVeinsEnabled;
        this.noodleCavesEnabled = noodleCavesEnabled;
    }

    public StructureSettings structureSettings() {
        return this.structureSettings;
    }

    public NoiseSettings noiseSettings() {
        return this.noiseSettings;
    }

    public BlockState getDefaultBlock() {
        return this.defaultBlock;
    }

    public BlockState getDefaultFluid() {
        return this.defaultFluid;
    }

    public int getBedrockRoofPosition() {
        return this.bedrockRoofPosition;
    }

    public int getBedrockFloorPosition() {
        return this.bedrockFloorPosition;
    }

    public int seaLevel() {
        return this.seaLevel;
    }

    public int getMinSurfaceLevel() {
        return this.minSurfaceLevel;
    }

    @Deprecated
    protected boolean disableMobGeneration() {
        return this.disableMobGeneration;
    }

    protected boolean isAquifersEnabled() {
        return this.aquifersEnabled;
    }

    protected boolean isNoiseCavesEnabled() {
        return this.noiseCavesEnabled;
    }

    protected boolean isDeepslateEnabled() {
        return this.deepslateEnabled;
    }

    protected boolean isOreVeinsEnabled() {
        return this.oreVeinsEnabled;
    }

    protected boolean isNoodleCavesEnabled() {
        return this.noodleCavesEnabled;
    }

    public boolean stable(ResourceKey<NoiseGeneratorSettings> settings) {
        return Objects.equals(this, BuiltinRegistries.NOISE_GENERATOR_SETTINGS.get(settings));
    }

    private static NoiseGeneratorSettings register(ResourceKey<NoiseGeneratorSettings> key, NoiseGeneratorSettings settings) {
        BuiltinRegistries.register(BuiltinRegistries.NOISE_GENERATOR_SETTINGS, key.location(), settings);
        return settings;
    }

    public static NoiseGeneratorSettings bootstrap() {
        return BUILTIN_OVERWORLD;
    }

    private static NoiseGeneratorSettings endLikePreset(
        StructureSettings structureSettings, BlockState defaultBlock, BlockState defaultFluid, boolean disableMobGeneration, boolean islandNoiseOverride
    ) {
        return new NoiseGeneratorSettings(
            structureSettings,
            NoiseSettings.create(
                0,
                128,
                new NoiseSamplingSettings(2.0, 1.0, 80.0, 160.0),
                new NoiseSlideSettings(-3000, 64, -46),
                new NoiseSlideSettings(-30, 7, 1),
                2,
                1,
                0.0,
                0.0,
                true,
                false,
                islandNoiseOverride,
                false
            ),
            defaultBlock,
            defaultFluid,
            Integer.MIN_VALUE,
            Integer.MIN_VALUE,
            0,
            0,
            disableMobGeneration,
            false,
            false,
            false,
            false,
            false
        );
    }

    private static NoiseGeneratorSettings netherLikePreset(StructureSettings structureSettings, BlockState defaultBlock, BlockState defaultFluid) {
        Map<StructureFeature<?>, StructureFeatureConfiguration> map = Maps.newHashMap(StructureSettings.DEFAULTS);
        map.put(StructureFeature.RUINED_PORTAL, new StructureFeatureConfiguration(25, 10, 34222645));
        return new NoiseGeneratorSettings(
            new StructureSettings(Optional.ofNullable(structureSettings.stronghold()), map),
            NoiseSettings.create(
                0,
                128,
                new NoiseSamplingSettings(1.0, 3.0, 80.0, 60.0),
                new NoiseSlideSettings(120, 3, 0),
                new NoiseSlideSettings(320, 4, -1),
                1,
                2,
                0.0,
                0.019921875,
                false,
                false,
                false,
                false
            ),
            defaultBlock,
            defaultFluid,
            0,
            0,
            32,
            0,
            false,
            false,
            false,
            false,
            false,
            false
        );
    }

    private static NoiseGeneratorSettings overworld(StructureSettings structureSettings, boolean isAmplified) {
        double d = 0.9999999814507745;
        return new NoiseGeneratorSettings(
            structureSettings,
            NoiseSettings.create(
                0,
                256,
                new NoiseSamplingSettings(0.9999999814507745, 0.9999999814507745, 80.0, 160.0),
                new NoiseSlideSettings(-10, 3, 0),
                new NoiseSlideSettings(15, 3, 0),
                1,
                2,
                1.0,
                -0.46875,
                true,
                true,
                false,
                isAmplified
            ),
            Blocks.STONE.defaultBlockState(),
            Blocks.WATER.defaultBlockState(),
            Integer.MIN_VALUE,
            0,
            63,
            0,
            false,
            false,
            false,
            false,
            false,
            false
        );
    }

    static {
        register(AMPLIFIED, overworld(new StructureSettings(true), true));
        register(NETHER, netherLikePreset(new StructureSettings(false), Blocks.NETHERRACK.defaultBlockState(), Blocks.LAVA.defaultBlockState()));
        register(END, endLikePreset(new StructureSettings(false), Blocks.END_STONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), true, true));
        register(CAVES, netherLikePreset(new StructureSettings(true), Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState()));
        register(FLOATING_ISLANDS, endLikePreset(new StructureSettings(true), Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), false, false));
    }
}

