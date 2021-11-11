package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.StrongholdConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;

public class StructureSettings {
    public static final Codec<StructureSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(StrongholdConfiguration.CODEC.optionalFieldOf("stronghold").forGetter((structureSettings) -> {
            return Optional.ofNullable(structureSettings.stronghold);
        }), Codec.simpleMap(Registry.STRUCTURE_FEATURE.byNameCodec(), StructureFeatureConfiguration.CODEC, Registry.STRUCTURE_FEATURE).fieldOf("structures").forGetter((structureSettings) -> {
            return structureSettings.structureConfig;
        })).apply(instance, (BiFunction)(StructureSettings::new));
    });
    public static final ImmutableMap<StructureFeature<?>, StructureFeatureConfiguration> DEFAULTS;
    public static final StrongholdConfiguration DEFAULT_STRONGHOLD;
    private final Map<StructureFeature<?>, StructureFeatureConfiguration> structureConfig;
    private final ImmutableMap<StructureFeature<?>, ImmutableMultimap<ConfiguredStructureFeature<?, ?>, ResourceKey<Biome>>> configuredStructures;
    @Nullable
    private final StrongholdConfiguration stronghold;

    private StructureSettings(Map<StructureFeature<?>, StructureFeatureConfiguration> map, @Nullable StrongholdConfiguration strongholdConfiguration) {
        this.stronghold = strongholdConfiguration;
        this.structureConfig = map;
        HashMap<StructureFeature<?>, ImmutableMultimap.Builder<ConfiguredStructureFeature<?, ?>, ResourceKey<Biome>>> hashMap = new HashMap();
        StructureFeatures.registerStructures((configuredStructureFeature, resourceKey) -> {
            ((ImmutableMultimap.Builder)hashMap.computeIfAbsent(configuredStructureFeature.feature, (structureFeature) -> {
                return ImmutableMultimap.builder();
            })).put(configuredStructureFeature, resourceKey);
        });
        this.configuredStructures = (ImmutableMap)hashMap.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, (entry) -> {
            return ((ImmutableMultimap.Builder)entry.getValue()).build();
        }));
    }

    public StructureSettings(Optional<StrongholdConfiguration> optional, Map<StructureFeature<?>, StructureFeatureConfiguration> map) {
        this(map, (StrongholdConfiguration)optional.orElse((Object)null));
    }

    public StructureSettings(boolean bl) {
        this((Map)Maps.newHashMap(DEFAULTS), (StrongholdConfiguration)(bl ? DEFAULT_STRONGHOLD : null));
    }

    @VisibleForTesting
    public Map<StructureFeature<?>, StructureFeatureConfiguration> structureConfig() {
        return this.structureConfig;
    }

    @Nullable
    public StructureFeatureConfiguration getConfig(StructureFeature<?> structureFeature) {
        return (StructureFeatureConfiguration)this.structureConfig.get(structureFeature);
    }

    @Nullable
    public StrongholdConfiguration stronghold() {
        return this.stronghold;
    }

    public ImmutableMultimap<ConfiguredStructureFeature<?, ?>, ResourceKey<Biome>> structures(StructureFeature<?> structureFeature) {
        return (ImmutableMultimap)this.configuredStructures.getOrDefault(structureFeature, ImmutableMultimap.of());
    }

    static {
        DEFAULTS = ImmutableMap.builder().put(StructureFeature.VILLAGE, new StructureFeatureConfiguration(34, 8, 10387312)).put(StructureFeature.DESERT_PYRAMID, new StructureFeatureConfiguration(32, 8, 14357617)).put(StructureFeature.IGLOO, new StructureFeatureConfiguration(32, 8, 14357618)).put(StructureFeature.JUNGLE_TEMPLE, new StructureFeatureConfiguration(32, 8, 14357619)).put(StructureFeature.SWAMP_HUT, new StructureFeatureConfiguration(32, 8, 14357620)).put(StructureFeature.PILLAGER_OUTPOST, new StructureFeatureConfiguration(32, 8, 165745296)).put(StructureFeature.STRONGHOLD, new StructureFeatureConfiguration(1, 0, 0)).put(StructureFeature.OCEAN_MONUMENT, new StructureFeatureConfiguration(32, 5, 10387313)).put(StructureFeature.END_CITY, new StructureFeatureConfiguration(20, 11, 10387313)).put(StructureFeature.WOODLAND_MANSION, new StructureFeatureConfiguration(80, 20, 10387319)).put(StructureFeature.BURIED_TREASURE, new StructureFeatureConfiguration(1, 0, 0)).put(StructureFeature.MINESHAFT, new StructureFeatureConfiguration(1, 0, 0)).put(StructureFeature.RUINED_PORTAL, new StructureFeatureConfiguration(40, 15, 34222645)).put(StructureFeature.SHIPWRECK, new StructureFeatureConfiguration(24, 4, 165745295)).put(StructureFeature.OCEAN_RUIN, new StructureFeatureConfiguration(20, 8, 14357621)).put(StructureFeature.BASTION_REMNANT, new StructureFeatureConfiguration(27, 4, 30084232)).put(StructureFeature.NETHER_BRIDGE, new StructureFeatureConfiguration(27, 4, 30084232)).put(StructureFeature.NETHER_FOSSIL, new StructureFeatureConfiguration(2, 1, 14357921)).build();
        Iterator var0 = Registry.STRUCTURE_FEATURE.iterator();

        StructureFeature structureFeature;
        do {
            if (!var0.hasNext()) {
                DEFAULT_STRONGHOLD = new StrongholdConfiguration(32, 3, 128);
                return;
            }

            structureFeature = (StructureFeature)var0.next();
        } while(DEFAULTS.containsKey(structureFeature));

        throw new IllegalStateException("Structure feature without default settings: " + Registry.STRUCTURE_FEATURE.getKey(structureFeature));
    }
}

