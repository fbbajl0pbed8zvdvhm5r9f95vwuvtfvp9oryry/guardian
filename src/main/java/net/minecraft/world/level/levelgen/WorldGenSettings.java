package net.minecraft.world.level.levelgen;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Properties;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenSettings {
    public static final Codec<WorldGenSettings> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.LONG.fieldOf("seed").stable().forGetter(WorldGenSettings::seed),
                    Codec.BOOL.fieldOf("generate_features").orElse(true).stable().forGetter(WorldGenSettings::generateFeatures),
                    Codec.BOOL.fieldOf("bonus_chest").orElse(false).stable().forGetter(WorldGenSettings::generateBonusChest),
                    MappedRegistry.dataPackCodec(Registry.LEVEL_STEM_REGISTRY, Lifecycle.stable(), LevelStem.CODEC)
                        .xmap(LevelStem::sortMap, Function.identity())
                        .fieldOf("dimensions")
                        .forGetter(WorldGenSettings::dimensions),
                    Codec.STRING.optionalFieldOf("legacy_custom_options").stable().forGetter(worldGenSettings -> worldGenSettings.legacyCustomOptions)
                )
                .apply(instance, instance.stable(WorldGenSettings::new))
        )
        .comapFlatMap(WorldGenSettings::guardExperimental, Function.identity());
    private static final Logger LOGGER = LogManager.getLogger();
    private final long seed;
    private final boolean generateFeatures;
    private final boolean generateBonusChest;
    private final MappedRegistry<LevelStem> dimensions;
    private final Optional<String> legacyCustomOptions;

    private DataResult<WorldGenSettings> guardExperimental() {
        LevelStem levelStem = this.dimensions.get(LevelStem.OVERWORLD);
        if (levelStem == null) {
            return DataResult.error("Overworld settings missing");
        } else {
            return this.stable() ? DataResult.success(this, Lifecycle.stable()) : DataResult.success(this);
        }
    }

    private boolean stable() {
        return LevelStem.stable(this.seed, this.dimensions);
    }

    public WorldGenSettings(long seed, boolean generateFeatures, boolean generateBonusChest, MappedRegistry<LevelStem> dimensions) {
        this(seed, generateFeatures, generateBonusChest, dimensions, Optional.empty());
        LevelStem levelStem = dimensions.get(LevelStem.OVERWORLD);
        if (levelStem == null) {
            throw new IllegalStateException("Overworld settings missing");
        }
    }

    private WorldGenSettings(
        long seed, boolean generateFeatures, boolean generateBonusChest, MappedRegistry<LevelStem> dimensions, Optional<String> legacyCustomOptions
    ) {
        this.seed = seed;
        this.generateFeatures = generateFeatures;
        this.generateBonusChest = generateBonusChest;
        this.dimensions = dimensions;
        this.legacyCustomOptions = legacyCustomOptions;
    }

    public static WorldGenSettings demoSettings(RegistryAccess registryAccess) {
        int i = "North Carolina".hashCode();
        return new WorldGenSettings(
            i,
            true,
            true,
            withOverworld(
                registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                DimensionType.defaultDimensions(registryAccess, i),
                makeDefaultOverworld(registryAccess, i)
            )
        );
    }

    public static WorldGenSettings makeDefault(RegistryAccess registryAccess) {
        long l = new Random().nextLong();
        return new WorldGenSettings(
            l,
            true,
            false,
            withOverworld(
                registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                DimensionType.defaultDimensions(registryAccess, l),
                makeDefaultOverworld(registryAccess, l)
            )
        );
    }

    public static NoiseBasedChunkGenerator makeDefaultOverworld(RegistryAccess registryAccess, long l) {
        return makeDefaultOverworld(registryAccess, l, true);
    }

    public static NoiseBasedChunkGenerator makeDefaultOverworld(RegistryAccess registryAccess, long l, boolean bl) {
        return makeOverworld(registryAccess, l, NoiseGeneratorSettings.OVERWORLD, bl);
    }

    public static NoiseBasedChunkGenerator makeOverworld(RegistryAccess registryAccess, long l, ResourceKey<NoiseGeneratorSettings> resourceKey) {
        return makeOverworld(registryAccess, l, resourceKey, true);
    }

    public static NoiseBasedChunkGenerator makeOverworld(RegistryAccess registryAccess, long l, ResourceKey<NoiseGeneratorSettings> resourceKey, boolean bl) {
        return new NoiseBasedChunkGenerator(
            registryAccess.registryOrThrow(Registry.NOISE_REGISTRY),
            MultiNoiseBiomeSource.Preset.OVERWORLD.biomeSource(registryAccess.registryOrThrow(Registry.BIOME_REGISTRY), bl),
            l,
            () -> registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY).getOrThrow(resourceKey)
        );
    }

    public long seed() {
        return this.seed;
    }

    public boolean generateFeatures() {
        return this.generateFeatures;
    }

    public boolean generateBonusChest() {
        return this.generateBonusChest;
    }

    public static MappedRegistry<LevelStem> withOverworld(
        Registry<DimensionType> dimensionTypes, MappedRegistry<LevelStem> dimensions, ChunkGenerator chunkGenerator
    ) {
        LevelStem levelStem = dimensions.get(LevelStem.OVERWORLD);
        Supplier<DimensionType> supplier = () -> levelStem == null ? dimensionTypes.getOrThrow(DimensionType.OVERWORLD_LOCATION) : levelStem.type();
        return withOverworld(dimensions, supplier, chunkGenerator);
    }

    public static MappedRegistry<LevelStem> withOverworld(
        MappedRegistry<LevelStem> dimensions, Supplier<DimensionType> dimensionTypes, ChunkGenerator chunkGenerator
    ) {
        MappedRegistry<LevelStem> mappedRegistry = new MappedRegistry<>(Registry.LEVEL_STEM_REGISTRY, Lifecycle.experimental());
        mappedRegistry.register(LevelStem.OVERWORLD, new LevelStem(dimensionTypes, chunkGenerator), Lifecycle.stable());

        for (Entry<ResourceKey<LevelStem>, LevelStem> entry : dimensions.entrySet()) {
            ResourceKey<LevelStem> resourceKey = entry.getKey();
            if (resourceKey != LevelStem.OVERWORLD) {
                mappedRegistry.register(resourceKey, entry.getValue(), dimensions.lifecycle(entry.getValue()));
            }
        }

        return mappedRegistry;
    }

    public MappedRegistry<LevelStem> dimensions() {
        return this.dimensions;
    }

    public ChunkGenerator overworld() {
        LevelStem levelStem = this.dimensions.get(LevelStem.OVERWORLD);
        if (levelStem == null) {
            throw new IllegalStateException("Overworld settings missing");
        } else {
            return levelStem.generator();
        }
    }

    public ImmutableSet<ResourceKey<Level>> levels() {
        return this.dimensions().entrySet().stream().map(Entry::getKey).map(WorldGenSettings::levelStemToLevel).collect(ImmutableSet.toImmutableSet());
    }

    public static ResourceKey<Level> levelStemToLevel(ResourceKey<LevelStem> resourceKey) {
        return ResourceKey.create(Registry.DIMENSION_REGISTRY, resourceKey.location());
    }

    public static ResourceKey<LevelStem> levelToLevelStem(ResourceKey<Level> resourceKey) {
        return ResourceKey.create(Registry.LEVEL_STEM_REGISTRY, resourceKey.location());
    }

    public boolean isDebug() {
        return this.overworld() instanceof DebugLevelSource;
    }

    public boolean isFlatWorld() {
        return this.overworld() instanceof FlatLevelSource;
    }

    public boolean isOldCustomizedWorld() {
        return this.legacyCustomOptions.isPresent();
    }

    public WorldGenSettings withBonusChest() {
        return new WorldGenSettings(this.seed, this.generateFeatures, true, this.dimensions, this.legacyCustomOptions);
    }

    public WorldGenSettings withFeaturesToggled() {
        return new WorldGenSettings(this.seed, !this.generateFeatures, this.generateBonusChest, this.dimensions);
    }

    public WorldGenSettings withBonusChestToggled() {
        return new WorldGenSettings(this.seed, this.generateFeatures, !this.generateBonusChest, this.dimensions);
    }

    public static WorldGenSettings create(RegistryAccess registryAccess, Properties properties) {
        String string = MoreObjects.firstNonNull((String)properties.get("generator-settings"), "");
        properties.put("generator-settings", string);
        String string2 = MoreObjects.firstNonNull((String)properties.get("level-seed"), "");
        properties.put("level-seed", string2);
        String string3 = (String)properties.get("generate-structures");
        boolean bl = string3 == null || Boolean.parseBoolean(string3);
        properties.put("generate-structures", Objects.toString(bl));
        String string4 = (String)properties.get("level-type");
        String string5 = Optional.ofNullable(string4).map(stringx -> stringx.toLowerCase(Locale.ROOT)).orElse("default");
        properties.put("level-type", string5);
        long l = new Random().nextLong();
        if (!string2.isEmpty()) {
            try {
                long m = Long.parseLong(string2);
                if (m != 0L) {
                    l = m;
                }
            } catch (NumberFormatException numberFormatException) {
                l = string2.hashCode();
            }
        }

        Registry<DimensionType> registry = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<Biome> registry2 = registryAccess.registryOrThrow(Registry.BIOME_REGISTRY);
        MappedRegistry<LevelStem> mappedRegistry = DimensionType.defaultDimensions(registryAccess, l);
        switch (string5) {
            case "flat":
                JsonObject jsonObject = !string.isEmpty() ? GsonHelper.parse(string) : new JsonObject();
                Dynamic<JsonElement> dynamic = new Dynamic<>(JsonOps.INSTANCE, jsonObject);
                return new WorldGenSettings(
                    l,
                    bl,
                    false,
                    withOverworld(
                        registry,
                        mappedRegistry,
                        new FlatLevelSource(
                            FlatLevelGeneratorSettings.CODEC
                                .parse(dynamic)
                                .resultOrPartial(LOGGER::error)
                                .orElseGet(() -> FlatLevelGeneratorSettings.getDefault(registry2))
                        )
                    )
                );
            case "debug_all_block_states":
                return new WorldGenSettings(l, bl, false, withOverworld(registry, mappedRegistry, new DebugLevelSource(registry2)));
            case "amplified":
                return new WorldGenSettings(
                    l, bl, false, withOverworld(registry, mappedRegistry, makeOverworld(registryAccess, l, NoiseGeneratorSettings.AMPLIFIED))
                );
            case "largebiomes":
                return new WorldGenSettings(
                    l, bl, false, withOverworld(registry, mappedRegistry, makeOverworld(registryAccess, l, NoiseGeneratorSettings.LARGE_BIOMES))
                );
            default:
                return new WorldGenSettings(l, bl, false, withOverworld(registry, mappedRegistry, makeDefaultOverworld(registryAccess, l)));
        }
    }

    public WorldGenSettings withSeed(boolean hardcore, OptionalLong levelSeed) {
        long l = levelSeed.orElse(this.seed);
        MappedRegistry<LevelStem> mappedRegistry;
        if (levelSeed.isPresent()) {
            mappedRegistry = new MappedRegistry<>(Registry.LEVEL_STEM_REGISTRY, Lifecycle.experimental());
            long m = levelSeed.getAsLong();

            for (Entry<ResourceKey<LevelStem>, LevelStem> entry : this.dimensions.entrySet()) {
                ResourceKey<LevelStem> resourceKey = entry.getKey();
                mappedRegistry.register(
                    resourceKey,
                    new LevelStem(entry.getValue().typeSupplier(), entry.getValue().generator().withSeed(m)),
                    this.dimensions.lifecycle(entry.getValue())
                );
            }
        } else {
            mappedRegistry = this.dimensions;
        }

        WorldGenSettings worldGenSettings;
        if (this.isDebug()) {
            worldGenSettings = new WorldGenSettings(l, false, false, mappedRegistry);
        } else {
            worldGenSettings = new WorldGenSettings(l, this.generateFeatures(), this.generateBonusChest() && !hardcore, mappedRegistry);
        }

        return worldGenSettings;
    }
}

