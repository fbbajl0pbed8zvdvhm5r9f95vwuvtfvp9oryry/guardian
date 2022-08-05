package net.minecraft.world.level.levelgen.flat;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

public class FlatLevelGeneratorSettings {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<FlatLevelGeneratorSettings> CODEC = RecordCodecBuilder.<FlatLevelGeneratorSettings>create(
            instance -> instance.group(
                    RegistryOps.retrieveRegistry(Registry.BIOME_REGISTRY).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.biomes),
                    RegistryCodecs.homogeneousList(Registry.STRUCTURE_SET_REGISTRY)
                        .optionalFieldOf("structure_overrides")
                        .forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.structureOverrides),
                    FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter(FlatLevelGeneratorSettings::getLayersInfo),
                    Codec.BOOL.fieldOf("lakes").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.addLakes),
                    Codec.BOOL.fieldOf("features").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.decoration),
                    Biome.CODEC
                        .optionalFieldOf("biome")
                        .orElseGet(Optional::empty)
                        .forGetter(flatLevelGeneratorSettings -> Optional.of(flatLevelGeneratorSettings.biome))
                )
                .apply(instance, FlatLevelGeneratorSettings::new)
        )
        .comapFlatMap(FlatLevelGeneratorSettings::validateHeight, Function.identity())
        .stable();
    private final Registry<Biome> biomes;
    private final Optional<HolderSet<StructureSet>> structureOverrides;
    private final List<FlatLayerInfo> layersInfo = Lists.newArrayList();
    private Holder<Biome> biome;
    private final List<BlockState> layers;
    private boolean voidGen;
    private boolean decoration;
    private boolean addLakes;

    private static DataResult<FlatLevelGeneratorSettings> validateHeight(FlatLevelGeneratorSettings flatSettings) {
        int i = flatSettings.layersInfo.stream().mapToInt(FlatLayerInfo::getHeight).sum();
        return i > DimensionType.Y_SIZE
            ? DataResult.error("Sum of layer heights is > " + DimensionType.Y_SIZE, flatSettings)
            : DataResult.success(flatSettings);
    }

    private FlatLevelGeneratorSettings(
        Registry<Biome> biomes,
        Optional<HolderSet<StructureSet>> structureOverrides,
        List<FlatLayerInfo> layersInfo,
        boolean addLakes,
        boolean decoration,
        Optional<Holder<Biome>> biome
    ) {
        this(structureOverrides, biomes);
        if (addLakes) {
            this.setAddLakes();
        }

        if (decoration) {
            this.setDecoration();
        }

        this.layersInfo.addAll(layersInfo);
        this.updateLayers();
        if (biome.isEmpty()) {
            LOGGER.error("Unknown biome, defaulting to plains");
            this.biome = biomes.getOrCreateHolderOrThrow(Biomes.PLAINS);
        } else {
            this.biome = biome.get();
        }
    }

    public FlatLevelGeneratorSettings(Optional<HolderSet<StructureSet>> structureOverrides, Registry<Biome> biomes) {
        this.biomes = biomes;
        this.structureOverrides = structureOverrides;
        this.biome = biomes.getOrCreateHolderOrThrow(Biomes.PLAINS);
        this.layers = Lists.newArrayList();
    }

    /**
     * @return A new {@code FlatLevelGeneratorSettings} populated from this one, but with the provided layers and structure settings.
     */
    public FlatLevelGeneratorSettings withLayers(List<FlatLayerInfo> layersInfo, Optional<HolderSet<StructureSet>> structureOverrides) {
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureOverrides, this.biomes);

        for (FlatLayerInfo flatLayerInfo : layersInfo) {
            flatLevelGeneratorSettings.layersInfo.add(new FlatLayerInfo(flatLayerInfo.getHeight(), flatLayerInfo.getBlockState().getBlock()));
            flatLevelGeneratorSettings.updateLayers();
        }

        flatLevelGeneratorSettings.setBiome(this.biome);
        if (this.decoration) {
            flatLevelGeneratorSettings.setDecoration();
        }

        if (this.addLakes) {
            flatLevelGeneratorSettings.setAddLakes();
        }

        return flatLevelGeneratorSettings;
    }

    public void setDecoration() {
        this.decoration = true;
    }

    public void setAddLakes() {
        this.addLakes = true;
    }

    public BiomeGenerationSettings adjustGenerationSettings(Holder<Biome> holder) {
        if (!holder.equals(this.biome)) {
            return holder.value().getGenerationSettings();
        }

        BiomeGenerationSettings biomeGenerationSettings = this.getBiome().value().getGenerationSettings();
        BiomeGenerationSettings.Builder builder = new BiomeGenerationSettings.Builder();
        if (this.addLakes) {
            builder.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
            builder.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_SURFACE);
        }

        boolean bl = (!this.voidGen || holder.is(Biomes.THE_VOID)) && this.decoration;
        if (bl) {
            List<HolderSet<PlacedFeature>> list = biomeGenerationSettings.features();

            for (int i = 0; i < list.size(); i++) {
                if (i != GenerationStep.Decoration.UNDERGROUND_STRUCTURES.ordinal() && i != GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal()) {
                    for (Holder<PlacedFeature> holder2 : list.get(i)) {
                        builder.addFeature(i, holder2);
                    }
                }
            }
        }

        List<BlockState> list2 = this.getLayers();

        for (int j = 0; j < list2.size(); j++) {
            BlockState blockState = list2.get(j);
            if (!Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                list2.set(j, null);
                builder.addFeature(
                    GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PlacementUtils.inlinePlaced(Feature.FILL_LAYER, new LayerConfiguration(j, blockState))
                );
            }
        }

        return builder.build();
    }

    public Optional<HolderSet<StructureSet>> structureOverrides() {
        return this.structureOverrides;
    }

    /**
     * Return the biome used on this preset.
     */
    public Holder<Biome> getBiome() {
        return this.biome;
    }

    public void setBiome(Holder<Biome> biome) {
        this.biome = biome;
    }

    /**
     * Return the list of layers on this preset.
     */
    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }

    public List<BlockState> getLayers() {
        return this.layers;
    }

    public void updateLayers() {
        this.layers.clear();

        for (FlatLayerInfo flatLayerInfo : this.layersInfo) {
            for (int i = 0; i < flatLayerInfo.getHeight(); i++) {
                this.layers.add(flatLayerInfo.getBlockState());
            }
        }

        this.voidGen = this.layers.stream().allMatch(blockState -> blockState.is(Blocks.AIR));
    }

    public static FlatLevelGeneratorSettings getDefault(Registry<Biome> biomes, Registry<StructureSet> structureSets) {
        HolderSet<StructureSet> holderSet = HolderSet.direct(
            structureSets.getHolderOrThrow(BuiltinStructureSets.STRONGHOLDS), structureSets.getHolderOrThrow(BuiltinStructureSets.VILLAGES)
        );
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(Optional.of(holderSet), biomes);
        flatLevelGeneratorSettings.biome = biomes.getOrCreateHolderOrThrow(Biomes.PLAINS);
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flatLevelGeneratorSettings.updateLayers();
        return flatLevelGeneratorSettings;
    }
}

