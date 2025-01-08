package net.minecraft.entity.passive;

import java.util.List;
import java.util.Optional;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.biome.Biome;

public class PigVariants {
    public static final RegistryKey<PigVariant> TEMPERATE = of(AnimalTemperature.TEMPERATE.getName());
    public static final RegistryKey<PigVariant> WARM = of(AnimalTemperature.WARM.getName());
    public static final RegistryKey<PigVariant> COLD = of(AnimalTemperature.COLD.getName());
    public static final RegistryKey<PigVariant> DEFAULT = TEMPERATE;

    private static RegistryKey<PigVariant> of(String path) {
        return RegistryKey.of(RegistryKeys.PIG_VARIANT, Identifier.ofVanilla(path));
    }

    public static void bootstrap(Registerable<PigVariant> registry) {
        register(registry, TEMPERATE, PigVariant.Model.NORMAL, "pig", Optional.empty());
        register(registry, WARM, PigVariant.Model.NORMAL, "warm_pig", BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS);
        register(registry, COLD, PigVariant.Model.COLD, "cold_pig", BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS);
    }

    static void register(Registerable<PigVariant> registry, RegistryKey<PigVariant> key, PigVariant.Model model, String textureName, TagKey<Biome> biomes) {
        register(registry, key, model, textureName, Optional.of(registry.getRegistryLookup(RegistryKeys.BIOME).getOrThrow(biomes)));
    }

    static void register(
        Registerable<PigVariant> registry, RegistryKey<PigVariant> key, PigVariant.Model model, String textureName, Optional<RegistryEntryList<Biome>> biomes
    ) {
        Identifier identifier = Identifier.ofVanilla("entity/pig/" + textureName);
        registry.register(key, new PigVariant(model, identifier, biomes));
    }

    public static Optional<RegistryEntry.Reference<PigVariant>> fromBiome(Random random, DynamicRegistryManager registries, RegistryEntry<Biome> biomes) {
        Registry<PigVariant> registry = registries.getOrThrow(RegistryKeys.PIG_VARIANT);
        List<RegistryEntry.Reference<PigVariant>> list = registry.streamEntries()
            .filter(variant -> variant.value().getBiomes().isPresent() && variant.value().getBiomes().get().contains(biomes))
            .toList();
        if (!list.isEmpty()) {
            return Util.getRandomOrEmpty(list, random);
        }

        List<RegistryEntry.Reference<PigVariant>> list2 = registry.streamEntries().filter(variant -> variant.value().getBiomes().isEmpty()).toList();
        return Util.getRandomOrEmpty(list2, random);
    }
}

