package net.minecraft.world.level.levelgen.feature;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;
import org.slf4j.Logger;

public class FeatureCountTracker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final LoadingCache<ServerLevel, LevelData> data;

    public static void chunkDecorated(ServerLevel serverLevel) {
        try {
            ((LevelData)data.get(serverLevel)).chunksWithFeatures().increment();
        } catch (Exception var2) {
            LOGGER.error((String)"Failed to increment chunk count", (Throwable)var2);
        }

    }

    public static void featurePlaced(ServerLevel serverLevel, ConfiguredFeature<?, ?> configuredFeature, Optional<PlacedFeature> optional) {
        try {
            ((LevelData)data.get(serverLevel)).featureData().computeInt(new FeatureData(configuredFeature, optional), (featureData, integer) -> {
                return integer == null ? 1 : integer + 1;
            });
        } catch (Exception var4) {
            LOGGER.error((String)"Failed to increment feature count", (Throwable)var4);
        }

    }

    public static void clearCounts() {
        data.invalidateAll();
        LOGGER.debug("Cleared feature counts");
    }

    public static void logCounts() {
        LOGGER.debug("Logging feature counts:");
        data.asMap().forEach((serverLevel, levelData) -> {
            String string = serverLevel.dimension().location().toString();
            boolean bl = serverLevel.getServer().isRunning();
            Registry<PlacedFeature> registry = serverLevel.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
            String string2 = (bl ? "running" : "dead") + " " + string;
            Integer integer = levelData.chunksWithFeatures().getValue();
            LOGGER.debug(string2 + " total_chunks: " + integer);
            levelData.featureData().forEach((featureData, integer2) -> {
                Logger var10000 = LOGGER;
                String var10002 = String.format(Locale.ROOT, "%10d ", integer2);
                String var10003 = String.format(Locale.ROOT, "%10f ", (double)integer2 / (double)integer);
                Optional var10004 = featureData.topFeature();
                Objects.requireNonNull(registry);
                var10000.debug(string2 + " " + var10002 + var10003 + var10004.flatMap(registry::getResourceKey).map(ResourceKey::location) + " " + featureData.feature().feature() + " " + featureData.feature());
            });
        });
    }

    static {
        data = CacheBuilder.newBuilder().weakKeys().expireAfterAccess(5L, TimeUnit.MINUTES).build(new CacheLoader<ServerLevel, LevelData>() {
            public LevelData load(ServerLevel serverLevel) {
                return new LevelData(Object2IntMaps.synchronize(new Object2IntOpenHashMap()), new MutableInt(0));
            }
        });
    }

    static record LevelData(Object2IntMap<FeatureData> featureData, MutableInt chunksWithFeatures) {
        LevelData(Object2IntMap<FeatureData> object2IntMap, MutableInt mutableInt) {
            this.featureData = object2IntMap;
            this.chunksWithFeatures = mutableInt;
        }

        public Object2IntMap<FeatureData> featureData() {
            return this.featureData;
        }

        public MutableInt chunksWithFeatures() {
            return this.chunksWithFeatures;
        }
    }

    private static record FeatureData(ConfiguredFeature<?, ?> feature, Optional<PlacedFeature> topFeature) {
        FeatureData(ConfiguredFeature<?, ?> configuredFeature, Optional<PlacedFeature> optional) {
            this.feature = configuredFeature;
            this.topFeature = optional;
        }

        public ConfiguredFeature<?, ?> feature() {
            return this.feature;
        }

        public Optional<PlacedFeature> topFeature() {
            return this.topFeature;
        }
    }
}

