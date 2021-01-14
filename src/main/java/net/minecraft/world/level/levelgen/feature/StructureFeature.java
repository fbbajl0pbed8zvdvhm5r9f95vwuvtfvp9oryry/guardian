package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MineshaftConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OceanRuinConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RuinedPortalConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ShipwreckConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.NetherFossilFeature;
import net.minecraft.world.level.levelgen.structure.OceanRuinFeature;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class StructureFeature<C extends FeatureConfiguration> {
    public static final BiMap<String, StructureFeature<?>> STRUCTURES_REGISTRY = HashBiMap.create();
    private static final Map<StructureFeature<?>, GenerationStep.Decoration> STEP = Maps.newHashMap();
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructureFeature<JigsawConfiguration> PILLAGER_OUTPOST = register(
        "Pillager_Outpost", new PillagerOutpostFeature(JigsawConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<MineshaftConfiguration> MINESHAFT = register(
        "Mineshaft", new MineshaftFeature(MineshaftConfiguration.CODEC), GenerationStep.Decoration.UNDERGROUND_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> WOODLAND_MANSION = register(
        "Mansion", new WoodlandMansionFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> JUNGLE_TEMPLE = register(
        "Jungle_Pyramid", new JunglePyramidFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> DESERT_PYRAMID = register(
        "Desert_Pyramid", new DesertPyramidFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> IGLOO = register(
        "Igloo", new IglooFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<RuinedPortalConfiguration> RUINED_PORTAL = register(
        "Ruined_Portal", new RuinedPortalFeature(RuinedPortalConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<ShipwreckConfiguration> SHIPWRECK = register(
        "Shipwreck", new ShipwreckFeature(ShipwreckConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final SwamplandHutFeature SWAMP_HUT = register(
        "Swamp_Hut", new SwamplandHutFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> STRONGHOLD = register(
        "Stronghold", new StrongholdFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.STRONGHOLDS
    );
    public static final StructureFeature<NoneFeatureConfiguration> OCEAN_MONUMENT = register(
        "Monument", new OceanMonumentFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<OceanRuinConfiguration> OCEAN_RUIN = register(
        "Ocean_Ruin", new OceanRuinFeature(OceanRuinConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> NETHER_BRIDGE = register(
        "Fortress", new NetherFortressFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.UNDERGROUND_DECORATION
    );
    public static final StructureFeature<NoneFeatureConfiguration> END_CITY = register(
        "EndCity", new EndCityFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<ProbabilityFeatureConfiguration> BURIED_TREASURE = register(
        "Buried_Treasure", new BuriedTreasureFeature(ProbabilityFeatureConfiguration.CODEC), GenerationStep.Decoration.UNDERGROUND_STRUCTURES
    );
    public static final StructureFeature<JigsawConfiguration> VILLAGE = register(
        "Village", new VillageFeature(JigsawConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final StructureFeature<NoneFeatureConfiguration> NETHER_FOSSIL = register(
        "Nether_Fossil", new NetherFossilFeature(NoneFeatureConfiguration.CODEC), GenerationStep.Decoration.UNDERGROUND_DECORATION
    );
    public static final StructureFeature<JigsawConfiguration> BASTION_REMNANT = register(
        "Bastion_Remnant", new BastionFeature(JigsawConfiguration.CODEC), GenerationStep.Decoration.SURFACE_STRUCTURES
    );
    public static final List<StructureFeature<?>> NOISE_AFFECTING_FEATURES = ImmutableList.of(PILLAGER_OUTPOST, VILLAGE, NETHER_FOSSIL);
    private static final ResourceLocation JIGSAW_RENAME = new ResourceLocation("jigsaw");
    private static final Map<ResourceLocation, ResourceLocation> RENAMES = ImmutableMap.<ResourceLocation, ResourceLocation>builder()
        .put(new ResourceLocation("nvi"), JIGSAW_RENAME)
        .put(new ResourceLocation("pcp"), JIGSAW_RENAME)
        .put(new ResourceLocation("bastionremnant"), JIGSAW_RENAME)
        .put(new ResourceLocation("runtime"), JIGSAW_RENAME)
        .build();
    private final Codec<ConfiguredStructureFeature<C, StructureFeature<C>>> configuredStructureCodec;

    private static <F extends StructureFeature<?>> F register(String name, F structure, GenerationStep.Decoration decorationStage) {
        STRUCTURES_REGISTRY.put(name.toLowerCase(Locale.ROOT), structure);
        STEP.put(structure, decorationStage);
        return Registry.register(Registry.STRUCTURE_FEATURE, name.toLowerCase(Locale.ROOT), structure);
    }

    public StructureFeature(Codec<C> codec) {
        this.configuredStructureCodec = codec.fieldOf("config")
            .xmap(
                featureConfiguration -> new ConfiguredStructureFeature<>(this, (C)featureConfiguration),
                configuredStructureFeature -> configuredStructureFeature.config
            )
            .codec();
    }

    public GenerationStep.Decoration step() {
        return STEP.get(this);
    }

    public static void bootstrap() {
    }

    @Nullable
    public static StructureStart<?> loadStaticStart(StructureManager structureManager, CompoundTag compoundTag, long l) {
        String string = compoundTag.getString("id");
        if ("INVALID".equals(string)) {
            return StructureStart.INVALID_START;
        }

        StructureFeature<?> structureFeature = Registry.STRUCTURE_FEATURE.get(new ResourceLocation(string.toLowerCase(Locale.ROOT)));
        if (structureFeature == null) {
            LOGGER.error("Unknown feature id: {}", string);
            return null;
        }

        int i = compoundTag.getInt("ChunkX");
        int j = compoundTag.getInt("ChunkZ");
        int k = compoundTag.getInt("references");
        BoundingBox boundingBox = compoundTag.contains("BB") ? new BoundingBox(compoundTag.getIntArray("BB")) : BoundingBox.getUnknownBox();
        ListTag listTag = compoundTag.getList("Children", 10);

        try {
            StructureStart<?> structureStart = structureFeature.createStart(i, j, boundingBox, k, l);

            for (int m = 0; m < listTag.size(); m++) {
                CompoundTag compoundTag2 = listTag.getCompound(m);
                String string2 = compoundTag2.getString("id").toLowerCase(Locale.ROOT);
                ResourceLocation resourceLocation = new ResourceLocation(string2);
                ResourceLocation resourceLocation2 = RENAMES.getOrDefault(resourceLocation, resourceLocation);
                StructurePieceType structurePieceType = Registry.STRUCTURE_PIECE.get(resourceLocation2);
                if (structurePieceType == null) {
                    LOGGER.error("Unknown structure piece id: {}", resourceLocation2);
                } else {
                    try {
                        StructurePiece structurePiece = structurePieceType.load(structureManager, compoundTag2);
                        structureStart.getPieces().add(structurePiece);
                    } catch (Exception exception) {
                        LOGGER.error("Exception loading structure piece with id {}", resourceLocation2, exception);
                    }
                }
            }

            return structureStart;
        } catch (Exception exception2) {
            LOGGER.error("Failed Start with id {}", string, exception2);
            return null;
        }
    }

    public Codec<ConfiguredStructureFeature<C, StructureFeature<C>>> configuredStructureCodec() {
        return this.configuredStructureCodec;
    }

    public ConfiguredStructureFeature<C, ? extends StructureFeature<C>> configured(C config) {
        return new ConfiguredStructureFeature<>(this, config);
    }

    @Nullable
    public BlockPos getNearestGeneratedFeature(
        LevelReader level,
        StructureFeatureManager structureManager,
        BlockPos pos,
        int searchRadius,
        boolean skipKnownStructures,
        long seed,
        StructureFeatureConfiguration config
    ) {
        int i = config.spacing();
        int j = pos.getX() >> 4;
        int k = pos.getZ() >> 4;
        int l = 0;
        WorldgenRandom worldgenRandom = new WorldgenRandom();

        while (l <= searchRadius) {
            for (int m = -l; m <= l; m++) {
                boolean bl = m == -l || m == l;

                for (int n = -l; n <= l; n++) {
                    boolean bl2 = n == -l || n == l;
                    if (bl || bl2) {
                        int o = j + i * m;
                        int p = k + i * n;
                        ChunkPos chunkPos = this.getPotentialFeatureChunk(config, seed, worldgenRandom, o, p);
                        ChunkAccess chunkAccess = level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
                        StructureStart<?> structureStart = structureManager.getStartForFeature(SectionPos.of(chunkAccess.getPos(), 0), this, chunkAccess);
                        if (structureStart != null && structureStart.isValid()) {
                            if (skipKnownStructures && structureStart.canBeReferenced()) {
                                structureStart.addReference();
                                return structureStart.getLocatePos();
                            }

                            if (!skipKnownStructures) {
                                return structureStart.getLocatePos();
                            }
                        }

                        if (l == 0) {
                            break;
                        }
                    }
                }

                if (l == 0) {
                    break;
                }
            }

            l++;
        }

        return null;
    }

    protected boolean linearSeparation() {
        return true;
    }

    public final ChunkPos getPotentialFeatureChunk(StructureFeatureConfiguration separationSettings, long seed, WorldgenRandom random, int x, int z) {
        int i = separationSettings.spacing();
        int j = separationSettings.separation();
        int k = Math.floorDiv(x, i);
        int l = Math.floorDiv(z, i);
        random.setLargeFeatureWithSalt(seed, k, l, separationSettings.salt());
        int m;
        int n;
        if (this.linearSeparation()) {
            m = random.nextInt(i - j);
            n = random.nextInt(i - j);
        } else {
            m = (random.nextInt(i - j) + random.nextInt(i - j)) / 2;
            n = (random.nextInt(i - j) + random.nextInt(i - j)) / 2;
        }

        return new ChunkPos(k * i + m, l * i + n);
    }

    protected boolean isFeatureChunk(
        ChunkGenerator chunkGenerator,
        BiomeSource biomeSource,
        long l,
        WorldgenRandom worldgenRandom,
        int i,
        int j,
        Biome biome,
        ChunkPos chunkPos,
        C featureConfiguration
    ) {
        return true;
    }

    private StructureStart<C> createStart(int i, int j, BoundingBox boundingBox, int k, long l) {
        return this.getStartFactory().create(this, i, j, boundingBox, k, l);
    }

    public StructureStart<?> generate(
        RegistryAccess registryAccess,
        ChunkGenerator chunkGenerator,
        BiomeSource biomeSource,
        StructureManager structureManager,
        long l,
        ChunkPos chunkPos,
        Biome biome,
        int i,
        WorldgenRandom worldgenRandom,
        StructureFeatureConfiguration structureFeatureConfiguration,
        C featureConfiguration
    ) {
        ChunkPos chunkPos2 = this.getPotentialFeatureChunk(structureFeatureConfiguration, l, worldgenRandom, chunkPos.x, chunkPos.z);
        if (chunkPos.x == chunkPos2.x
            && chunkPos.z == chunkPos2.z
            && this.isFeatureChunk(chunkGenerator, biomeSource, l, worldgenRandom, chunkPos.x, chunkPos.z, biome, chunkPos2, featureConfiguration)) {
            StructureStart<C> structureStart = this.createStart(chunkPos.x, chunkPos.z, BoundingBox.getUnknownBox(), i, l);
            structureStart.generatePieces(registryAccess, chunkGenerator, structureManager, chunkPos.x, chunkPos.z, biome, featureConfiguration);
            if (structureStart.isValid()) {
                return structureStart;
            }
        }

        return StructureStart.INVALID_START;
    }

    public abstract StructureFeature.StructureStartFactory<C> getStartFactory();

    public String getFeatureName() {
        return STRUCTURES_REGISTRY.inverse().get(this);
    }

    public List<MobSpawnSettings.SpawnerData> getSpecialEnemies() {
        return ImmutableList.of();
    }

    public List<MobSpawnSettings.SpawnerData> getSpecialAnimals() {
        return ImmutableList.of();
    }

    public interface StructureStartFactory<C extends FeatureConfiguration> {
        StructureStart<C> create(StructureFeature<C> structureFeature, int i, int j, BoundingBox boundingBox, int k, long l);
    }
}

