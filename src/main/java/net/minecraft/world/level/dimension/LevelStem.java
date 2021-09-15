package net.minecraft.world.level.dimension;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

public final class LevelStem {
    public static final Codec<LevelStem> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(DimensionType.CODEC.fieldOf("type").flatXmap(ExtraCodecs.nonNullSupplierCheck(), ExtraCodecs.nonNullSupplierCheck()).forGetter(LevelStem::typeSupplier), ChunkGenerator.CODEC.fieldOf("generator").forGetter(LevelStem::generator)).apply(instance, (App)instance.stable(LevelStem::new));
    });
    public static final ResourceKey<LevelStem> OVERWORLD;
    public static final ResourceKey<LevelStem> NETHER;
    public static final ResourceKey<LevelStem> END;
    private static final Set<ResourceKey<LevelStem>> BUILTIN_ORDER;
    private final Supplier<DimensionType> type;
    private final ChunkGenerator generator;

    public LevelStem(Supplier<DimensionType> supplier, ChunkGenerator chunkGenerator) {
        this.type = supplier;
        this.generator = chunkGenerator;
    }

    public Supplier<DimensionType> typeSupplier() {
        return this.type;
    }

    public DimensionType type() {
        return (DimensionType)this.type.get();
    }

    public ChunkGenerator generator() {
        return this.generator;
    }

    public static MappedRegistry<LevelStem> sortMap(MappedRegistry<LevelStem> mappedRegistry) {
        MappedRegistry<LevelStem> mappedRegistry2 = new MappedRegistry(Registry.LEVEL_STEM_REGISTRY, Lifecycle.experimental());
        Iterator var2 = BUILTIN_ORDER.iterator();

        while(var2.hasNext()) {
            ResourceKey<LevelStem> resourceKey = (ResourceKey)var2.next();
            LevelStem levelStem = (LevelStem)mappedRegistry.get(resourceKey);
            if (levelStem != null) {
                mappedRegistry2.register(resourceKey, levelStem, mappedRegistry.lifecycle(levelStem));
            }
        }

        var2 = mappedRegistry.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<ResourceKey<LevelStem>, LevelStem> entry = (Map.Entry)var2.next();
            ResourceKey<LevelStem> resourceKey2 = (ResourceKey)entry.getKey();
            if (!BUILTIN_ORDER.contains(resourceKey2)) {
                mappedRegistry2.register(resourceKey2, (LevelStem)entry.getValue(), mappedRegistry.lifecycle((LevelStem)entry.getValue()));
            }
        }

        return mappedRegistry2;
    }

    public static boolean stable(long l, MappedRegistry<LevelStem> mappedRegistry) {
        List<Map.Entry<ResourceKey<LevelStem>, LevelStem>> list = Lists.newArrayList((Iterable)mappedRegistry.entrySet());
        if (list.size() != BUILTIN_ORDER.size()) {
            return false;
        } else {
            Map.Entry<ResourceKey<LevelStem>, LevelStem> entry = (Map.Entry)list.get(0);
            Map.Entry<ResourceKey<LevelStem>, LevelStem> entry2 = (Map.Entry)list.get(1);
            Map.Entry<ResourceKey<LevelStem>, LevelStem> entry3 = (Map.Entry)list.get(2);
            if (entry.getKey() == OVERWORLD && entry2.getKey() == NETHER && entry3.getKey() == END) {
                if (!((LevelStem)entry.getValue()).type().equalTo(DimensionType.DEFAULT_OVERWORLD) && ((LevelStem)entry.getValue()).type() != DimensionType.DEFAULT_OVERWORLD_CAVES) {
                    return false;
                } else if (!((LevelStem)entry2.getValue()).type().equalTo(DimensionType.DEFAULT_NETHER)) {
                    return false;
                } else if (!((LevelStem)entry3.getValue()).type().equalTo(DimensionType.DEFAULT_END)) {
                    return false;
                } else if (((LevelStem)entry2.getValue()).generator() instanceof NoiseBasedChunkGenerator && ((LevelStem)entry3.getValue()).generator() instanceof NoiseBasedChunkGenerator) {
                    NoiseBasedChunkGenerator noiseBasedChunkGenerator = (NoiseBasedChunkGenerator)((LevelStem)entry2.getValue()).generator();
                    NoiseBasedChunkGenerator noiseBasedChunkGenerator2 = (NoiseBasedChunkGenerator)((LevelStem)entry3.getValue()).generator();
                    if (!noiseBasedChunkGenerator.stable(l, NoiseGeneratorSettings.NETHER)) {
                        return false;
                    } else if (!noiseBasedChunkGenerator2.stable(l, NoiseGeneratorSettings.END)) {
                        return false;
                    } else if (!(noiseBasedChunkGenerator.getBiomeSource() instanceof MultiNoiseBiomeSource)) {
                        return false;
                    } else {
                        MultiNoiseBiomeSource multiNoiseBiomeSource = (MultiNoiseBiomeSource)noiseBasedChunkGenerator.getBiomeSource();
                        if (!multiNoiseBiomeSource.stable(MultiNoiseBiomeSource.Preset.NETHER)) {
                            return false;
                        } else {
                            BiomeSource biomeSource = ((LevelStem)entry.getValue()).generator().getBiomeSource();
                            if (biomeSource instanceof MultiNoiseBiomeSource && !((MultiNoiseBiomeSource)biomeSource).stable(MultiNoiseBiomeSource.Preset.OVERWORLD)) {
                                return false;
                            } else if (!(noiseBasedChunkGenerator2.getBiomeSource() instanceof TheEndBiomeSource)) {
                                return false;
                            } else {
                                TheEndBiomeSource theEndBiomeSource = (TheEndBiomeSource)noiseBasedChunkGenerator2.getBiomeSource();
                                return theEndBiomeSource.stable(l);
                            }
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    static {
        OVERWORLD = ResourceKey.create(Registry.LEVEL_STEM_REGISTRY, new ResourceLocation("overworld"));
        NETHER = ResourceKey.create(Registry.LEVEL_STEM_REGISTRY, new ResourceLocation("the_nether"));
        END = ResourceKey.create(Registry.LEVEL_STEM_REGISTRY, new ResourceLocation("the_end"));
        BUILTIN_ORDER = Sets.newLinkedHashSet(ImmutableList.of(OVERWORLD, NETHER, END));
    }
}

