package net.minecraft.world.level.levelgen;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Codecs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;

public final class NoiseGeneratorSettings {
    public static final Codec<NoiseGeneratorSettings> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(StructureSettings.CODEC.fieldOf("structures").forGetter(NoiseGeneratorSettings::structureSettings), NoiseSettings.CODEC.fieldOf("noise").forGetter(NoiseGeneratorSettings::noiseSettings), BlockState.CODEC.fieldOf("default_block").forGetter(NoiseGeneratorSettings::getDefaultBlock), BlockState.CODEC.fieldOf("default_fluid").forGetter(NoiseGeneratorSettings::getDefaultFluid), Codecs.intRange(-20, 276).fieldOf("bedrock_roof_position").forGetter(NoiseGeneratorSettings::getBedrockRoofPosition), Codecs.intRange(-20, 276).fieldOf("bedrock_floor_position").forGetter(NoiseGeneratorSettings::getBedrockFloorPosition), Codecs.intRange(0, 255).fieldOf("sea_level").forGetter(NoiseGeneratorSettings::seaLevel), Codec.BOOL.fieldOf("disable_mob_generation").forGetter(NoiseGeneratorSettings::disableMobGeneration)).apply(instance, (Function8)(NoiseGeneratorSettings::new));
    });
    public static final Codec<NoiseGeneratorSettings> CODEC;
    private final StructureSettings structureSettings;
    private final NoiseSettings noiseSettings;
    private final BlockState defaultBlock;
    private final BlockState defaultFluid;
    private final int bedrockRoofPosition;
    private final int bedrockFloorPosition;
    private final int seaLevel;
    private final boolean disableMobGeneration;
    private final Optional<Preset> preset;

    private NoiseGeneratorSettings(StructureSettings structureSettings, NoiseSettings noiseSettings, BlockState blockState, BlockState blockState2, int i, int j, int k, boolean bl) {
        this(structureSettings, noiseSettings, blockState, blockState2, i, j, k, bl, Optional.empty());
    }

    private NoiseGeneratorSettings(StructureSettings structureSettings, NoiseSettings noiseSettings, BlockState blockState, BlockState blockState2, int i, int j, int k, boolean bl, Optional<Preset> optional) {
        this.structureSettings = structureSettings;
        this.noiseSettings = noiseSettings;
        this.defaultBlock = blockState;
        this.defaultFluid = blockState2;
        this.bedrockRoofPosition = i;
        this.bedrockFloorPosition = j;
        this.seaLevel = k;
        this.disableMobGeneration = bl;
        this.preset = optional;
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

    @Deprecated
    protected boolean disableMobGeneration() {
        return this.disableMobGeneration;
    }

    public boolean stable(Preset preset) {
        return Objects.equals(this.preset, Optional.of(preset));
    }

    static {
        CODEC = Codec.either(NoiseGeneratorSettings.Preset.CODEC, DIRECT_CODEC).xmap((either) -> {
            return (NoiseGeneratorSettings)either.map(Preset::settings, Function.identity());
        }, (noiseGeneratorSettings) -> {
            return (Either)noiseGeneratorSettings.preset.map(Either::left).orElseGet(() -> {
                return Either.right(noiseGeneratorSettings);
            });
        });
    }

    public static class Preset {
        private static final Map<ResourceLocation, Preset> BY_NAME = Maps.newHashMap();
        public static final Codec<Preset> CODEC;
        public static final Preset OVERWORLD;
        public static final Preset AMPLIFIED;
        public static final Preset NETHER;
        public static final Preset END;
        public static final Preset CAVES;
        public static final Preset FLOATING_ISLANDS;
        private final Component description;
        private final ResourceLocation name;
        private final NoiseGeneratorSettings settings;

        public Preset(String string, Function<Preset, NoiseGeneratorSettings> function) {
            this.name = new ResourceLocation(string);
            this.description = new TranslatableComponent("generator.noise." + string);
            this.settings = (NoiseGeneratorSettings)function.apply(this);
            BY_NAME.put(this.name, this);
        }

        public NoiseGeneratorSettings settings() {
            return this.settings;
        }

        private static NoiseGeneratorSettings end(StructureSettings structureSettings, BlockState blockState, BlockState blockState2, Preset preset, boolean bl, boolean bl2) {
            return new NoiseGeneratorSettings(structureSettings, new NoiseSettings(128, new NoiseSamplingSettings(2.0, 1.0, 80.0, 160.0), new NoiseSlideSettings(-3000, 64, -46), new NoiseSlideSettings(-30, 7, 1), 2, 1, 0.0, 0.0, true, false, bl2, false), blockState, blockState2, -10, -10, 0, bl, Optional.of(preset));
        }

        private static NoiseGeneratorSettings nether(StructureSettings structureSettings, BlockState blockState, BlockState blockState2, Preset preset) {
            Map<StructureFeature<?>, StructureFeatureConfiguration> map = Maps.newHashMap(StructureSettings.DEFAULTS);
            map.put(StructureFeature.RUINED_PORTAL, new StructureFeatureConfiguration(25, 10, 34222645));
            return new NoiseGeneratorSettings(new StructureSettings(Optional.ofNullable(structureSettings.stronghold()), map), new NoiseSettings(128, new NoiseSamplingSettings(1.0, 3.0, 80.0, 60.0), new NoiseSlideSettings(120, 3, 0), new NoiseSlideSettings(320, 4, -1), 1, 2, 0.0, 0.019921875, false, false, false, false), blockState, blockState2, 0, 0, 32, false, Optional.of(preset));
        }

        private static NoiseGeneratorSettings overworld(StructureSettings structureSettings, boolean bl, Preset preset) {
            double d = 0.9999999814507745;
            return new NoiseGeneratorSettings(structureSettings, new NoiseSettings(256, new NoiseSamplingSettings(0.9999999814507745, 0.9999999814507745, 80.0, 160.0), new NoiseSlideSettings(-10, 3, 0), new NoiseSlideSettings(-30, 0, 0), 1, 2, 1.0, -0.46875, true, true, false, bl), Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), -10, 0, 63, false, Optional.of(preset));
        }

        static {
            CODEC = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
                return (DataResult)Optional.ofNullable(BY_NAME.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                    return DataResult.error("Unknown preset: " + resourceLocation);
                });
            }, (preset) -> {
                return DataResult.success(preset.name);
            }).stable();
            OVERWORLD = new Preset("overworld", (preset) -> {
                return overworld(new StructureSettings(true), false, preset);
            });
            AMPLIFIED = new Preset("amplified", (preset) -> {
                return overworld(new StructureSettings(true), true, preset);
            });
            NETHER = new Preset("nether", (preset) -> {
                return nether(new StructureSettings(false), Blocks.NETHERRACK.defaultBlockState(), Blocks.LAVA.defaultBlockState(), preset);
            });
            END = new Preset("end", (preset) -> {
                return end(new StructureSettings(false), Blocks.END_STONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), preset, true, true);
            });
            CAVES = new Preset("caves", (preset) -> {
                return nether(new StructureSettings(false), Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), preset);
            });
            FLOATING_ISLANDS = new Preset("floating_islands", (preset) -> {
                return end(new StructureSettings(false), Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), preset, false, false);
            });
        }
    }
}

