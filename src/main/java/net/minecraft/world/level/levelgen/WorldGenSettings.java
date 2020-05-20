package net.minecraft.world.level.levelgen;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Properties;
import java.util.Random;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.biome.OverworldBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenSettings {
    public static final Codec<WorldGenSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.LONG.fieldOf("seed").stable().forGetter(WorldGenSettings::seed), Codec.BOOL.fieldOf("generate_features").withDefault((Object)true).stable().forGetter(WorldGenSettings::generateFeatures), Codec.BOOL.fieldOf("bonus_chest").withDefault((Object)false).stable().forGetter(WorldGenSettings::generateBonusChest), Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(Registry.DIMENSION_TYPE_REGISTRY), ResourceKey::location), Codec.mapPair(DimensionType.CODEC.fieldOf("type"), ChunkGenerator.CODEC.fieldOf("generator")).codec()).xmap(DimensionType::sortMap, Function.identity()).fieldOf("dimensions").forGetter(WorldGenSettings::dimensions), Codec.STRING.optionalFieldOf("legacy_custom_options").stable().forGetter((worldGenSettings) -> {
            return worldGenSettings.legacyCustomOptions;
        })).apply(instance, (App)instance.stable(WorldGenSettings::new));
    }).comapFlatMap(WorldGenSettings::guardExperimental, Function.identity());
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int DEMO_SEED = "North Carolina".hashCode();
    public static final WorldGenSettings DEMO_SETTINGS;
    public static final WorldGenSettings TEST_SETTINGS;
    private final long seed;
    private final boolean generateFeatures;
    private final boolean generateBonusChest;
    private final LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> dimensions;
    private final Optional<String> legacyCustomOptions;

    private DataResult<WorldGenSettings> guardExperimental() {
        return this.stable() ? DataResult.success(this, Lifecycle.stable()) : DataResult.success(this);
    }

    private boolean stable() {
        return DimensionType.stable(this.seed, this.dimensions);
    }

    public WorldGenSettings(long l, boolean bl, boolean bl2, LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> linkedHashMap) {
        this(l, bl, bl2, linkedHashMap, Optional.empty());
    }

    private WorldGenSettings(long l, boolean bl, boolean bl2, LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> linkedHashMap, Optional<String> optional) {
        this.seed = l;
        this.generateFeatures = bl;
        this.generateBonusChest = bl2;
        this.dimensions = linkedHashMap;
        this.legacyCustomOptions = optional;
    }

    public static WorldGenSettings makeDefault() {
        long l = (new Random()).nextLong();
        return new WorldGenSettings(l, true, false, withOverworld(DimensionType.defaultDimensions(l), makeDefaultOverworld(l)));
    }

    public static NoiseBasedChunkGenerator makeDefaultOverworld(long l) {
        return new NoiseBasedChunkGenerator(new OverworldBiomeSource(l, false, false), l, NoiseGeneratorSettings.Preset.OVERWORLD.settings());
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

    public static LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> withOverworld(LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> linkedHashMap, ChunkGenerator chunkGenerator) {
        LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> linkedHashMap2 = Maps.newLinkedHashMap();
        Pair<DimensionType, ChunkGenerator> pair = (Pair)linkedHashMap.get(DimensionType.OVERWORLD_LOCATION);
        DimensionType dimensionType = pair == null ? DimensionType.defaultOverworld() : (DimensionType)pair.getFirst();
        linkedHashMap2.put(DimensionType.OVERWORLD_LOCATION, Pair.of(dimensionType, chunkGenerator));
        Iterator var5 = linkedHashMap.entrySet().iterator();

        while(var5.hasNext()) {
            Map.Entry<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> entry = (Map.Entry)var5.next();
            if (!Objects.equals(entry.getKey(), DimensionType.OVERWORLD_LOCATION)) {
                linkedHashMap2.put(entry.getKey(), entry.getValue());
            }
        }

        return linkedHashMap2;
    }

    public LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> dimensions() {
        return this.dimensions;
    }

    public ChunkGenerator overworld() {
        Pair<DimensionType, ChunkGenerator> pair = (Pair)this.dimensions.get(DimensionType.OVERWORLD_LOCATION);
        return (ChunkGenerator)(pair == null ? makeDefaultOverworld((new Random()).nextLong()) : (ChunkGenerator)pair.getSecond());
    }

    public boolean isDebug() {
        return this.overworld() instanceof DebugLevelSource;
    }

    public boolean isFlatWorld() {
        return this.overworld() instanceof FlatLevelSource;
    }

    @Environment(EnvType.CLIENT)
    public boolean isOldCustomizedWorld() {
        return this.legacyCustomOptions.isPresent();
    }

    public WorldGenSettings withBonusChest() {
        return new WorldGenSettings(this.seed, this.generateFeatures, true, this.dimensions, this.legacyCustomOptions);
    }

    public static WorldGenSettings create(Properties properties) {
        String string = (String)MoreObjects.firstNonNull((String)properties.get("generator-settings"), "");
        properties.put("generator-settings", string);
        String string2 = (String)MoreObjects.firstNonNull((String)properties.get("level-seed"), "");
        properties.put("level-seed", string2);
        String string3 = (String)properties.get("generate-structures");
        boolean bl = string3 == null || Boolean.parseBoolean(string3);
        properties.put("generate-structures", Objects.toString(bl));
        String string4 = (String)properties.get("level-type");
        String string5 = (String)Optional.ofNullable(string4).map((stringx) -> {
            return stringx.toLowerCase(Locale.ROOT);
        }).orElse("default");
        properties.put("level-type", string5);
        long l = (new Random()).nextLong();
        if (!string2.isEmpty()) {
            try {
                long m = Long.parseLong(string2);
                if (m != 0L) {
                    l = m;
                }
            } catch (NumberFormatException var14) {
                l = (long)string2.hashCode();
            }
        }

        LinkedHashMap<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> linkedHashMap = DimensionType.defaultDimensions(l);
        switch (string5) {
            case "flat":
                JsonObject jsonObject = !string.isEmpty() ? GsonHelper.parse(string) : new JsonObject();
                Dynamic<JsonElement> dynamic = new Dynamic(JsonOps.INSTANCE, jsonObject);
                DataResult var10008 = FlatLevelGeneratorSettings.CODEC.parse(dynamic);
                Logger var10009 = LOGGER;
                var10009.getClass();
                return new WorldGenSettings(l, bl, false, withOverworld(linkedHashMap, new FlatLevelSource((FlatLevelGeneratorSettings)var10008.resultOrPartial(var10009::error).orElseGet(FlatLevelGeneratorSettings::getDefault))));
            case "debug_all_block_states":
                return new WorldGenSettings(l, bl, false, withOverworld(linkedHashMap, DebugLevelSource.INSTANCE));
            default:
                return new WorldGenSettings(l, bl, false, withOverworld(linkedHashMap, makeDefaultOverworld(l)));
        }
    }

    @Environment(EnvType.CLIENT)
    public WorldGenSettings withFeaturesToggled() {
        return new WorldGenSettings(this.seed, !this.generateFeatures, this.generateBonusChest, this.dimensions);
    }

    @Environment(EnvType.CLIENT)
    public WorldGenSettings withBonusChestToggled() {
        return new WorldGenSettings(this.seed, this.generateFeatures, !this.generateBonusChest, this.dimensions);
    }

    @Environment(EnvType.CLIENT)
    public WorldGenSettings withSeed(boolean bl, OptionalLong optionalLong) {
        long l = optionalLong.orElse(this.seed);
        LinkedHashMap linkedHashMap2;
        if (optionalLong.isPresent()) {
            linkedHashMap2 = Maps.newLinkedHashMap();
            long m = optionalLong.getAsLong();
            Iterator var9 = this.dimensions.entrySet().iterator();

            while(var9.hasNext()) {
                Map.Entry<ResourceKey<DimensionType>, Pair<DimensionType, ChunkGenerator>> entry = (Map.Entry)var9.next();
                linkedHashMap2.put(entry.getKey(), Pair.of(((Pair)entry.getValue()).getFirst(), ((ChunkGenerator)((Pair)entry.getValue()).getSecond()).withSeed(m)));
            }
        } else {
            linkedHashMap2 = this.dimensions;
        }

        WorldGenSettings worldGenSettings2;
        if (this.isDebug()) {
            worldGenSettings2 = new WorldGenSettings(l, false, false, linkedHashMap2);
        } else {
            worldGenSettings2 = new WorldGenSettings(l, this.generateFeatures(), this.generateBonusChest() && !bl, linkedHashMap2);
        }

        return worldGenSettings2;
    }

    static {
        DEMO_SETTINGS = new WorldGenSettings((long)DEMO_SEED, true, true, withOverworld(DimensionType.defaultDimensions((long)DEMO_SEED), makeDefaultOverworld((long)DEMO_SEED)));
        TEST_SETTINGS = new WorldGenSettings(0L, false, false, withOverworld(DimensionType.defaultDimensions(0L), new FlatLevelSource(FlatLevelGeneratorSettings.getDefault())));
    }
}

