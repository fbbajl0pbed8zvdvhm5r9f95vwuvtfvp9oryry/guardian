package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;
import org.slf4j.Logger;

public class PackStuff {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static WorldDataConfiguration configurePackRepository(
        PackRepository packRepository, WorldDataConfiguration worldDataConfiguration, boolean bl, boolean bl2
    ) {
        DataPackConfig dataPackConfig = worldDataConfiguration.dataPacks();
        FeatureFlagSet featureFlagSet = bl ? FeatureFlagSet.of() : worldDataConfiguration.enabledFeatures();
        FeatureFlagSet featureFlagSet2 = bl ? FeatureFlags.REGISTRY.allFlags() : worldDataConfiguration.enabledFeatures();
        packRepository.reload();
        if (bl2) {
            return configureRepositoryWithSelection(packRepository, List.of("vanilla"), featureFlagSet, false);
        }

        Set<String> set = Sets.newLinkedHashSet();

        for (String string : dataPackConfig.getEnabled()) {
            if (packRepository.isAvailable(string)) {
                set.add(string);
            } else {
                LOGGER.warn("Missing data pack {}", string);
            }
        }

        for (Pack pack : packRepository.getAvailablePacks()) {
            String string2 = pack.getId();
            if (!dataPackConfig.getDisabled().contains(string2)) {
                FeatureFlagSet featureFlagSet3 = pack.getRequestedFeatures();
                boolean bl3 = set.contains(string2);
                if (!bl3 && pack.getPackSource().shouldAddAutomatically()) {
                    if (featureFlagSet3.isSubsetOf(featureFlagSet2)) {
                        LOGGER.info("Found new data pack {}, loading it automatically", string2);
                        set.add(string2);
                    } else {
                        LOGGER.info(
                            "Found new data pack {}, but can't load it due to missing features {}",
                            string2,
                            FeatureFlags.printMissingFlags(featureFlagSet2, featureFlagSet3)
                        );
                    }
                }

                if (bl3 && !featureFlagSet3.isSubsetOf(featureFlagSet2)) {
                    LOGGER.warn(
                        "Pack {} requires features {} that are not enabled for this world, disabling pack.",
                        string2,
                        FeatureFlags.printMissingFlags(featureFlagSet2, featureFlagSet3)
                    );
                    set.remove(string2);
                }
            }
        }

        if (set.isEmpty()) {
            LOGGER.info("No datapacks selected, forcing vanilla");
            set.add("vanilla");
        }

        return configureRepositoryWithSelection(packRepository, set, featureFlagSet, true);
    }

    private static WorldDataConfiguration configureRepositoryWithSelection(
        PackRepository packRepository, Collection<String> collection, FeatureFlagSet featureFlagSet, boolean bl
    ) {
        packRepository.setSelected(collection);
        enableForcedFeaturePacks(packRepository, featureFlagSet);
        DataPackConfig dataPackConfig = getSelectedPacks(packRepository, bl);
        FeatureFlagSet featureFlagSet2 = packRepository.getRequestedFeatureFlags().join(featureFlagSet);
        return new WorldDataConfiguration(dataPackConfig, featureFlagSet2);
    }

    private static void enableForcedFeaturePacks(PackRepository packRepository, FeatureFlagSet featureFlagSet) {
        FeatureFlagSet featureFlagSet2 = packRepository.getRequestedFeatureFlags();
        FeatureFlagSet featureFlagSet3 = featureFlagSet.subtract(featureFlagSet2);
        if (!featureFlagSet3.isEmpty()) {
            Set<String> set = new ObjectArraySet<>(packRepository.getSelectedIds());

            for (Pack pack : packRepository.getAvailablePacks()) {
                if (featureFlagSet3.isEmpty()) {
                    break;
                }

                if (pack.getPackSource() == PackSource.FEATURE) {
                    String string = pack.getId();
                    FeatureFlagSet featureFlagSet4 = pack.getRequestedFeatures();
                    if (!featureFlagSet4.isEmpty() && featureFlagSet4.intersects(featureFlagSet3) && featureFlagSet4.isSubsetOf(featureFlagSet)) {
                        if (!set.add(string)) {
                            throw new IllegalStateException("Tried to force '" + string + "', but it was already enabled");
                        }

                        LOGGER.info("Found feature pack ('{}') for requested feature, forcing to enabled", string);
                        featureFlagSet3 = featureFlagSet3.subtract(featureFlagSet4);
                    }
                }
            }

            packRepository.setSelected(set);
        }
    }

    public static DataPackConfig getSelectedPacks(PackRepository packRepository, boolean bl) {
        Collection<String> collection = packRepository.getSelectedIds();
        List<String> list = ImmutableList.copyOf(collection);
        List<String> list2 = bl ? packRepository.getAvailableIds().stream().filter(string -> !collection.contains(string)).toList() : List.of();
        return new DataPackConfig(list, list2);
    }
}

