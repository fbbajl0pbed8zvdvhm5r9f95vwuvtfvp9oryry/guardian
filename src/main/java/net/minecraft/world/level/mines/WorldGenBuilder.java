package net.minecraft.world.level.mines;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeBuilder;
import net.minecraft.world.level.biome.BiomeModificationBuilder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.apache.commons.lang3.function.TriFunction;

public class WorldGenBuilder {
    private final Set<ResourceKey<Biome>> enabledBiomes = new HashSet<>();
    private final Map<MobCategory, List<Weighted<MobSpawnSettings.SpawnerData>>> enabledMobs = new HashMap<>();
    private final List<WorldGenBuilder.Processor<DimensionType>> dimensionTypeProcessors = new ArrayList<>();
    private final HolderLookup.Provider registries;
    private final List<BiomeModificationBuilder> changedBiomes = new ArrayList<>();
    private ResourceKey<NoiseGeneratorSettings> baseGeneratorSettings = NoiseGeneratorSettings.OVERWORLD;
    private Optional<WorldGenBuilder.ChunkGeneratorGenerator> chunkGeneratorOverride = Optional.empty();
    private final List<Consumer<NoiseGeneratorSettings.Builder>> noiseModifiers = new ArrayList<>();
    private MineSpawnStrategy spawnStrategy = MineSpawnStrategy.SURFACE;

    public WorldGenBuilder(HolderLookup.Provider provider) {
        this.registries = provider;
    }

    public HolderLookup.Provider registries() {
        return this.registries;
    }

    public <T> Holder<T> getOrThrow(ResourceKey<T> resourceKey) {
        return this.registries.getOrThrow(resourceKey);
    }

    public WorldGenBuilder addBiome(ResourceKey<Biome> resourceKey) {
        this.enabledBiomes.add(resourceKey);
        return this;
    }

    public WorldGenBuilder addMobSpawn(MobCategory mobCategory, int i, MobSpawnSettings.SpawnerData spawnerData) {
        this.enabledMobs.computeIfAbsent(mobCategory, mobCategoryx -> new ArrayList<>()).add(new Weighted<>(spawnerData, i));
        return this;
    }

    public WorldGenBuilder changeDimensionType(WorldGenBuilder.Processor<DimensionType> processor) {
        this.dimensionTypeProcessors.add(processor);
        return this;
    }

    public WorldGenBuilder changeBiome(ResourceKey<Biome> resourceKey, Consumer<BiomeModificationBuilder> consumer) {
        return this.changeBiomes(biomeModificationBuilder -> consumer.accept(biomeModificationBuilder.thatMatch(reference -> reference.key() == resourceKey)));
    }

    public WorldGenBuilder changeBiomes(Consumer<BiomeModificationBuilder> consumer) {
        BiomeModificationBuilder biomeModificationBuilder = new BiomeModificationBuilder();
        consumer.accept(biomeModificationBuilder);
        this.changedBiomes.add(biomeModificationBuilder);
        return this;
    }

    public WorldGenBuilder setNoiseGenerationBase(ResourceKey<NoiseGeneratorSettings> resourceKey) {
        this.baseGeneratorSettings = resourceKey;
        return this;
    }

    public WorldGenBuilder changeNoiseGeneration(Consumer<NoiseGeneratorSettings.Builder> consumer) {
        this.noiseModifiers.add(consumer);
        return this;
    }

    public WorldGenBuilder withSpawnStrategy(MineSpawnStrategy mineSpawnStrategy) {
        this.spawnStrategy = mineSpawnStrategy;
        return this;
    }

    public WorldGenBuilder withCustomChunkGenerator(WorldGenBuilder.ChunkGeneratorGenerator chunkGeneratorGenerator) {
        this.chunkGeneratorOverride = Optional.of(chunkGeneratorGenerator);
        return this;
    }

    public ChunkGenerator createChunkGenerator(String string) {
        HolderLookup.RegistryLookup<Biome> registryLookup = this.registries.lookupOrThrow(Registries.BIOME);
        Stream<ResourceKey<Biome>> stream = this.enabledBiomes.isEmpty() ? registryLookup.listElementIds() : this.enabledBiomes.stream();
        List<WorldGenBuilder.ModifiedBiome> list = this.createModifiedBiomes(registryLookup, string);
        Map<ResourceKey<Biome>, ResourceKey<Biome>> map = list.stream()
            .collect(Collectors.toMap(WorldGenBuilder.ModifiedBiome::original, WorldGenBuilder.ModifiedBiome::modified));
        Map<Holder<Biome>, Holder<Biome>> map2 = map.entrySet()
            .stream()
            .collect(Collectors.toMap(entry -> registryLookup.getOrThrow(entry.getKey()), entry -> registryLookup.getOrThrow(entry.getValue())));
        List<Holder<Biome>> list2 = stream.map(
                resourceKey -> map2.getOrDefault(
                    registryLookup.getOrThrow((ResourceKey<Biome>)resourceKey), registryLookup.getOrThrow((ResourceKey<Biome>)resourceKey)
                )
            )
            .toList();
        MultiNoiseBiomeSourceParameterList multiNoiseBiomeSourceParameterList = new MultiNoiseBiomeSourceParameterList(list2, map2, registryLookup);
        MultiNoiseBiomeSource multiNoiseBiomeSource = MultiNoiseBiomeSource.createFromPreset(Holder.direct(multiNoiseBiomeSourceParameterList));
        HolderLookup.RegistryLookup<NoiseGeneratorSettings> registryLookup2 = this.registries.lookupOrThrow(Registries.NOISE_SETTINGS);
        NoiseGeneratorSettings.Builder builder = registryLookup2.getOrThrow(this.baseGeneratorSettings).value().asBuilder();
        this.noiseModifiers.forEach(consumer -> consumer.accept(builder));
        builder.modifySurfaceRule(ruleSource -> ruleSource.mapBiomes(map)).salt(string.hashCode());
        Holder<NoiseGeneratorSettings> holder = Holder.direct(builder.create());
        return this.chunkGeneratorOverride.isPresent()
            ? this.chunkGeneratorOverride.get().apply(this.registries, multiNoiseBiomeSource, holder)
            : new NoiseBasedChunkGenerator(multiNoiseBiomeSource, holder);
    }

    public Optional<DimensionType> createDimensionType(DimensionType dimensionType) {
        if (this.dimensionTypeProcessors.isEmpty()) {
            return Optional.empty();
        }

        DimensionType dimensionType2 = dimensionType;

        for (WorldGenBuilder.Processor<DimensionType> processor : this.dimensionTypeProcessors) {
            dimensionType2 = processor.apply(dimensionType2);
        }

        return dimensionType2.equals(dimensionType) ? Optional.empty() : Optional.of(dimensionType2);
    }

    public List<WorldGenBuilder.ModifiedBiome> createModifiedBiomes(HolderLookup<Biome> holderLookup, String string) {
        Stream<Holder.Reference<Biome>> stream;
        if (this.enabledBiomes.isEmpty()) {
            stream = holderLookup.listElements();
        } else {
            stream = this.enabledBiomes.stream().map(holderLookup::getOrThrow);
        }

        return stream.filter(reference -> !reference.key().location().getPath().startsWith("level"))
            .map(
                reference -> {
                    BiomeBuilder biomeBuilder = reference.value().asBuilder();

                    for (Entry<MobCategory, List<Weighted<MobSpawnSettings.SpawnerData>>> entry : this.enabledMobs.entrySet()) {
                        MobCategory mobCategory = entry.getKey();
                        List<Weighted<MobSpawnSettings.SpawnerData>> list = entry.getValue();
                        biomeBuilder.mobSpawnSettings().clearSpawns(mobCategory);

                        for (Weighted<MobSpawnSettings.SpawnerData> weighted : list) {
                            biomeBuilder.mobSpawnSettings().addSpawn(mobCategory, weighted.weight(), weighted.value());
                        }
                    }

                    this.changedBiomes.forEach(biomeModificationBuilder -> biomeModificationBuilder.apply(biomeBuilder));
                    Biome biome = biomeBuilder.build();
                    ResourceKey<Biome> resourceKey = biome.equals(reference.value())
                        ? reference.key()
                        : ResourceKey.create(Registries.BIOME, reference.key().location().withPrefix(string + "/"));
                    return new WorldGenBuilder.ModifiedBiome(reference.key(), resourceKey, biome);
                }
            )
            .filter(modifiedBiome -> modifiedBiome.original() != modifiedBiome.modified())
            .toList();
    }

    public MineSpawnStrategy spawnStrategy() {
        return this.spawnStrategy;
    }

    public interface ChunkGeneratorGenerator extends TriFunction<HolderLookup.Provider, BiomeSource, Holder<NoiseGeneratorSettings>, ChunkGenerator> {
    }

    public record ModifiedBiome(ResourceKey<Biome> original, ResourceKey<Biome> modified, Biome biome) {
    }

    public interface Processor<T> extends Function<T, T> {
    }
}

