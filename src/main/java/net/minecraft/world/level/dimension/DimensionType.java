package net.minecraft.world.level.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class DimensionType {
    public static final int BITS_FOR_Y = BlockPos.PACKED_Y_LENGTH;
    public static final int MIN_HEIGHT = 16;
    public static final int Y_SIZE = (1 << BITS_FOR_Y) - 32;
    public static final int MAX_Y = (Y_SIZE >> 1) - 1;
    public static final int MIN_Y = MAX_Y - Y_SIZE + 1;
    public static final int WAY_ABOVE_MAX_Y = MAX_Y << 4;
    public static final int WAY_BELOW_MIN_Y = MIN_Y << 4;
    public static final ResourceLocation OVERWORLD_EFFECTS = new ResourceLocation("overworld");
    public static final ResourceLocation NETHER_EFFECTS = new ResourceLocation("the_nether");
    public static final ResourceLocation END_EFFECTS = new ResourceLocation("the_end");
    public static final Codec<DimensionType> DIRECT_CODEC = RecordCodecBuilder.<DimensionType>create(
            instance -> instance.group(
                    Codec.LONG
                        .optionalFieldOf("fixed_time")
                        .xmap(
                            optional -> optional.map(OptionalLong::of).orElseGet(OptionalLong::empty),
                            optionalLong -> optionalLong.isPresent() ? Optional.of(optionalLong.getAsLong()) : Optional.empty()
                        )
                        .forGetter(dimensionType -> dimensionType.fixedTime),
                    Codec.BOOL.fieldOf("has_skylight").forGetter(DimensionType::hasSkyLight),
                    Codec.BOOL.fieldOf("has_ceiling").forGetter(DimensionType::hasCeiling),
                    Codec.BOOL.fieldOf("ultrawarm").forGetter(DimensionType::ultraWarm),
                    Codec.BOOL.fieldOf("natural").forGetter(DimensionType::natural),
                    Codec.doubleRange(1.0E-5F, 3.0E7).fieldOf("coordinate_scale").forGetter(DimensionType::coordinateScale),
                    Codec.BOOL.fieldOf("piglin_safe").forGetter(DimensionType::piglinSafe),
                    Codec.BOOL.fieldOf("bed_works").forGetter(DimensionType::bedWorks),
                    Codec.BOOL.fieldOf("respawn_anchor_works").forGetter(DimensionType::respawnAnchorWorks),
                    Codec.BOOL.fieldOf("has_raids").forGetter(DimensionType::hasRaids),
                    Codec.intRange(MIN_Y, MAX_Y).fieldOf("min_y").forGetter(DimensionType::minY),
                    Codec.intRange(16, Y_SIZE).fieldOf("height").forGetter(DimensionType::height),
                    Codec.intRange(0, Y_SIZE).fieldOf("logical_height").forGetter(DimensionType::logicalHeight),
                    ResourceLocation.CODEC.fieldOf("infiniburn").forGetter(dimensionType -> dimensionType.infiniburn),
                    ResourceLocation.CODEC.fieldOf("effects").orElse(OVERWORLD_EFFECTS).forGetter(dimensionType -> dimensionType.effectsLocation),
                    Codec.FLOAT.fieldOf("ambient_light").forGetter(dimensionType -> dimensionType.ambientLight)
                )
                .apply(instance, DimensionType::new)
        )
        .comapFlatMap(DimensionType::guardY, Function.identity());
    private static final int MOON_PHASES = 8;
    public static final float[] MOON_BRIGHTNESS_PER_PHASE = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
    public static final ResourceKey<DimensionType> OVERWORLD_LOCATION = ResourceKey.create(Registry.DIMENSION_TYPE_REGISTRY, new ResourceLocation("overworld"));
    public static final ResourceKey<DimensionType> NETHER_LOCATION = ResourceKey.create(Registry.DIMENSION_TYPE_REGISTRY, new ResourceLocation("the_nether"));
    public static final ResourceKey<DimensionType> END_LOCATION = ResourceKey.create(Registry.DIMENSION_TYPE_REGISTRY, new ResourceLocation("the_end"));
    protected static final DimensionType DEFAULT_OVERWORLD = create(
        OptionalLong.empty(),
        true,
        false,
        false,
        true,
        1.0,
        false,
        false,
        true,
        false,
        true,
        -64,
        384,
        384,
        BlockTags.INFINIBURN_OVERWORLD.getName(),
        OVERWORLD_EFFECTS,
        0.0F
    );
    protected static final DimensionType DEFAULT_NETHER = create(
        OptionalLong.of(18000L),
        false,
        true,
        true,
        false,
        8.0,
        false,
        true,
        false,
        true,
        false,
        0,
        256,
        128,
        BlockTags.INFINIBURN_NETHER.getName(),
        NETHER_EFFECTS,
        0.1F
    );
    protected static final DimensionType DEFAULT_END = create(
        OptionalLong.of(6000L),
        false,
        false,
        false,
        false,
        1.0,
        true,
        false,
        false,
        false,
        true,
        0,
        256,
        256,
        BlockTags.INFINIBURN_END.getName(),
        END_EFFECTS,
        0.0F
    );
    public static final ResourceKey<DimensionType> OVERWORLD_CAVES_LOCATION = ResourceKey.create(
        Registry.DIMENSION_TYPE_REGISTRY, new ResourceLocation("overworld_caves")
    );
    protected static final DimensionType DEFAULT_OVERWORLD_CAVES = create(
        OptionalLong.empty(),
        true,
        true,
        false,
        true,
        1.0,
        false,
        false,
        true,
        false,
        true,
        -64,
        384,
        384,
        BlockTags.INFINIBURN_OVERWORLD.getName(),
        OVERWORLD_EFFECTS,
        0.0F
    );
    public static final Codec<Supplier<DimensionType>> CODEC = RegistryFileCodec.create(Registry.DIMENSION_TYPE_REGISTRY, DIRECT_CODEC);
    private final OptionalLong fixedTime;
    private final boolean hasSkylight;
    private final boolean hasCeiling;
    private final boolean ultraWarm;
    private final boolean natural;
    private final double coordinateScale;
    private final boolean createDragonFight;
    private final boolean piglinSafe;
    private final boolean bedWorks;
    private final boolean respawnAnchorWorks;
    private final boolean hasRaids;
    private final int minY;
    private final int height;
    private final int logicalHeight;
    private final ResourceLocation infiniburn;
    private final ResourceLocation effectsLocation;
    private final float ambientLight;
    private final transient float[] brightnessRamp;

    private static DataResult<DimensionType> guardY(DimensionType dimensionType) {
        if (dimensionType.height() < 16) {
            return DataResult.error("height has to be at least 16");
        } else if (dimensionType.minY() + dimensionType.height() > MAX_Y + 1) {
            return DataResult.error("min_y + height cannot be higher than: " + (MAX_Y + 1));
        } else if (dimensionType.logicalHeight() > dimensionType.height()) {
            return DataResult.error("logical_height cannot be higher than height");
        } else if (dimensionType.height() % 16 != 0) {
            return DataResult.error("height has to be multiple of 16");
        } else {
            return dimensionType.minY() % 16 != 0 ? DataResult.error("min_y has to be a multiple of 16") : DataResult.success(dimensionType);
        }
    }

    private DimensionType(
        OptionalLong fixedTime,
        boolean hasSkylight,
        boolean hasCeiling,
        boolean ultraWarm,
        boolean natural,
        double coordinateScale,
        boolean piglinSafe,
        boolean bedWorks,
        boolean respawnAnchorWorks,
        boolean hasRaids,
        int minY,
        int height,
        int logicalHeight,
        ResourceLocation infiniburn,
        ResourceLocation effectsLocation,
        float ambientLight
    ) {
        this(
            fixedTime,
            hasSkylight,
            hasCeiling,
            ultraWarm,
            natural,
            coordinateScale,
            false,
            piglinSafe,
            bedWorks,
            respawnAnchorWorks,
            hasRaids,
            minY,
            height,
            logicalHeight,
            infiniburn,
            effectsLocation,
            ambientLight
        );
    }

    public static DimensionType create(
        OptionalLong fixedTime,
        boolean hasSkylight,
        boolean hasCeiling,
        boolean ultraWarm,
        boolean natural,
        double coordinateScale,
        boolean createDragonScale,
        boolean piglinSafe,
        boolean bedWorks,
        boolean respawnAnchorWorks,
        boolean hasRaids,
        int minY,
        int height,
        int logicalHeight,
        ResourceLocation infiniburn,
        ResourceLocation effectsLocation,
        float ambientLight
    ) {
        DimensionType dimensionType = new DimensionType(
            fixedTime,
            hasSkylight,
            hasCeiling,
            ultraWarm,
            natural,
            coordinateScale,
            createDragonScale,
            piglinSafe,
            bedWorks,
            respawnAnchorWorks,
            hasRaids,
            minY,
            height,
            logicalHeight,
            infiniburn,
            effectsLocation,
            ambientLight
        );
        guardY(dimensionType).error().ifPresent(partialResult -> {
            throw new IllegalStateException(partialResult.message());
        });
        return dimensionType;
    }

    @Deprecated
    private DimensionType(
        OptionalLong fixedTime,
        boolean hasSkylight,
        boolean hasCeiling,
        boolean ultraWarm,
        boolean natural,
        double coordinateScale,
        boolean createDragonFight,
        boolean piglinSafe,
        boolean bedWorks,
        boolean respawnAnchorWorks,
        boolean hasRaids,
        int minY,
        int height,
        int logicalHeight,
        ResourceLocation infiniburn,
        ResourceLocation effectsLocation,
        float ambientLight
    ) {
        this.fixedTime = fixedTime;
        this.hasSkylight = hasSkylight;
        this.hasCeiling = hasCeiling;
        this.ultraWarm = ultraWarm;
        this.natural = natural;
        this.coordinateScale = coordinateScale;
        this.createDragonFight = createDragonFight;
        this.piglinSafe = piglinSafe;
        this.bedWorks = bedWorks;
        this.respawnAnchorWorks = respawnAnchorWorks;
        this.hasRaids = hasRaids;
        this.minY = minY;
        this.height = height;
        this.logicalHeight = logicalHeight;
        this.infiniburn = infiniburn;
        this.effectsLocation = effectsLocation;
        this.ambientLight = ambientLight;
        this.brightnessRamp = fillBrightnessRamp(ambientLight);
    }

    private static float[] fillBrightnessRamp(float light) {
        float[] fs = new float[16];

        for (int i = 0; i <= 15; i++) {
            float f = i / 15.0F;
            float g = f / (4.0F - 3.0F * f);
            fs[i] = Mth.lerp(light, g, 1.0F);
        }

        return fs;
    }

    @Deprecated
    public static DataResult<ResourceKey<Level>> parseLegacy(Dynamic<?> dynamic) {
        Optional<Number> optional = dynamic.asNumber().result();
        if (optional.isPresent()) {
            int i = optional.get().intValue();
            if (i == -1) {
                return DataResult.success(Level.NETHER);
            }

            if (i == 0) {
                return DataResult.success(Level.OVERWORLD);
            }

            if (i == 1) {
                return DataResult.success(Level.END);
            }
        }

        return Level.RESOURCE_KEY_CODEC.parse(dynamic);
    }

    public static RegistryAccess registerBuiltin(RegistryAccess registryAccess) {
        WritableRegistry<DimensionType> writableRegistry = registryAccess.ownedRegistryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        writableRegistry.register(OVERWORLD_LOCATION, DEFAULT_OVERWORLD, Lifecycle.stable());
        writableRegistry.register(OVERWORLD_CAVES_LOCATION, DEFAULT_OVERWORLD_CAVES, Lifecycle.stable());
        writableRegistry.register(NETHER_LOCATION, DEFAULT_NETHER, Lifecycle.stable());
        writableRegistry.register(END_LOCATION, DEFAULT_END, Lifecycle.stable());
        return registryAccess;
    }

    public static MappedRegistry<LevelStem> defaultDimensions(RegistryAccess registryAccess, long seed) {
        return defaultDimensions(registryAccess, seed, true);
    }

    public static MappedRegistry<LevelStem> defaultDimensions(RegistryAccess registryAccess, long l, boolean bl) {
        MappedRegistry<LevelStem> mappedRegistry = new MappedRegistry<>(Registry.LEVEL_STEM_REGISTRY, Lifecycle.experimental());
        Registry<DimensionType> registry = registryAccess.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<Biome> registry2 = registryAccess.registryOrThrow(Registry.BIOME_REGISTRY);
        Registry<NoiseGeneratorSettings> registry3 = registryAccess.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
        Registry<NormalNoise.NoiseParameters> registry4 = registryAccess.registryOrThrow(Registry.NOISE_REGISTRY);
        mappedRegistry.register(
            LevelStem.NETHER,
            new LevelStem(
                () -> registry.getOrThrow(NETHER_LOCATION),
                new NoiseBasedChunkGenerator(
                    registry4, MultiNoiseBiomeSource.Preset.NETHER.biomeSource(registry2, bl), l, () -> registry3.getOrThrow(NoiseGeneratorSettings.NETHER)
                )
            ),
            Lifecycle.stable()
        );
        mappedRegistry.register(
            LevelStem.END,
            new LevelStem(
                () -> registry.getOrThrow(END_LOCATION),
                new NoiseBasedChunkGenerator(registry4, new TheEndBiomeSource(registry2, l), l, () -> registry3.getOrThrow(NoiseGeneratorSettings.END))
            ),
            Lifecycle.stable()
        );
        return mappedRegistry;
    }

    public static double getTeleportationScale(DimensionType firstType, DimensionType secondType) {
        double d = firstType.coordinateScale();
        double e = secondType.coordinateScale();
        return d / e;
    }

    @Deprecated
    public String getFileSuffix() {
        return this.equalTo(DEFAULT_END) ? "_end" : "";
    }

    public static Path getStorageFolder(ResourceKey<Level> dimensionKey, Path levelFolder) {
        if (dimensionKey == Level.OVERWORLD) {
            return levelFolder;
        } else if (dimensionKey == Level.END) {
            return levelFolder.resolve("DIM1");
        } else {
            return dimensionKey == Level.NETHER
                ? levelFolder.resolve("DIM-1")
                : levelFolder.resolve("dimensions").resolve(dimensionKey.location().getNamespace()).resolve(dimensionKey.location().getPath());
        }
    }

    public boolean hasSkyLight() {
        return this.hasSkylight;
    }

    public boolean hasCeiling() {
        return this.hasCeiling;
    }

    public boolean ultraWarm() {
        return this.ultraWarm;
    }

    public boolean natural() {
        return this.natural;
    }

    public double coordinateScale() {
        return this.coordinateScale;
    }

    public boolean piglinSafe() {
        return this.piglinSafe;
    }

    public boolean bedWorks() {
        return this.bedWorks;
    }

    public boolean respawnAnchorWorks() {
        return this.respawnAnchorWorks;
    }

    public boolean hasRaids() {
        return this.hasRaids;
    }

    public int minY() {
        return this.minY;
    }

    public int height() {
        return this.height;
    }

    public int logicalHeight() {
        return this.logicalHeight;
    }

    public boolean createDragonFight() {
        return this.createDragonFight;
    }

    public boolean hasFixedTime() {
        return this.fixedTime.isPresent();
    }

    public float timeOfDay(long dayTime) {
        double d = Mth.frac(this.fixedTime.orElse(dayTime) / 24000.0 - 0.25);
        double e = 0.5 - Math.cos(d * Math.PI) / 2.0;
        return (float)(d * 2.0 + e) / 3.0F;
    }

    public int moonPhase(long dayTime) {
        return (int)(dayTime / 24000L % 8L + 8L) % 8;
    }

    public float brightness(int light) {
        return this.brightnessRamp[light];
    }

    public Tag<Block> infiniburn() {
        Tag<Block> tag = BlockTags.getAllTags().getTag(this.infiniburn);
        return tag != null ? tag : BlockTags.INFINIBURN_OVERWORLD;
    }

    public ResourceLocation effectsLocation() {
        return this.effectsLocation;
    }

    public boolean equalTo(DimensionType type) {
        return this == type
            ? true
            : this.hasSkylight == type.hasSkylight
                && this.hasCeiling == type.hasCeiling
                && this.ultraWarm == type.ultraWarm
                && this.natural == type.natural
                && this.coordinateScale == type.coordinateScale
                && this.createDragonFight == type.createDragonFight
                && this.piglinSafe == type.piglinSafe
                && this.bedWorks == type.bedWorks
                && this.respawnAnchorWorks == type.respawnAnchorWorks
                && this.hasRaids == type.hasRaids
                && this.minY == type.minY
                && this.height == type.height
                && this.logicalHeight == type.logicalHeight
                && Float.compare(type.ambientLight, this.ambientLight) == 0
                && this.fixedTime.equals(type.fixedTime)
                && this.infiniburn.equals(type.infiniburn)
                && this.effectsLocation.equals(type.effectsLocation);
    }
}

