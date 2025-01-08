package net.minecraft.world.entity.animal;

import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

public class PigVariants {
    public static final ResourceKey<PigVariant> TEMPERATE = createKey(TemperatureVariant.TEMPERATE.getId());
    public static final ResourceKey<PigVariant> WARM = createKey(TemperatureVariant.WARM.getId());
    public static final ResourceKey<PigVariant> COLD = createKey(TemperatureVariant.COLD.getId());
    public static final ResourceKey<PigVariant> DEFAULT = TEMPERATE;

    private static ResourceKey<PigVariant> createKey(String string) {
        return ResourceKey.create(Registries.PIG_VARIANT, ResourceLocation.withDefaultNamespace(string));
    }

    public static void bootstrap(BootstrapContext<PigVariant> bootstrapContext) {
        register(bootstrapContext, TEMPERATE, PigVariant.ModelType.NORMAL, "pig", Optional.empty());
        register(bootstrapContext, WARM, PigVariant.ModelType.NORMAL, "warm_pig", BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS);
        register(bootstrapContext, COLD, PigVariant.ModelType.COLD, "cold_pig", BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS);
    }

    static void register(
        BootstrapContext<PigVariant> bootstrapContext, ResourceKey<PigVariant> resourceKey, PigVariant.ModelType modelType, String string, TagKey<Biome> tagKey
    ) {
        register(bootstrapContext, resourceKey, modelType, string, Optional.of(bootstrapContext.lookup(Registries.BIOME).getOrThrow(tagKey)));
    }

    static void register(
        BootstrapContext<PigVariant> bootstrapContext,
        ResourceKey<PigVariant> resourceKey,
        PigVariant.ModelType modelType,
        String string,
        Optional<HolderSet<Biome>> optional
    ) {
        ResourceLocation resourceLocation = ResourceLocation.withDefaultNamespace("entity/pig/" + string);
        bootstrapContext.register(resourceKey, new PigVariant(modelType, resourceLocation, optional));
    }

    public static Optional<Holder.Reference<PigVariant>> selectVariantToSpawn(RandomSource randomSource, RegistryAccess registryAccess, Holder<Biome> holder) {
        Registry<PigVariant> registry = registryAccess.lookupOrThrow(Registries.PIG_VARIANT);
        List<Holder.Reference<PigVariant>> list = registry.listElements()
            .filter(reference -> reference.value().biomes().isPresent() && reference.value().biomes().get().contains(holder))
            .toList();
        if (!list.isEmpty()) {
            return Util.getRandomSafe(list, randomSource);
        }

        List<Holder.Reference<PigVariant>> list2 = registry.listElements().filter(reference -> reference.value().biomes().isEmpty()).toList();
        return Util.getRandomSafe(list2, randomSource);
    }
}

