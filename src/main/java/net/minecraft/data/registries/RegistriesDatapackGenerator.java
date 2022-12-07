package net.minecraft.data.registries;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;

public class RegistriesDatapackGenerator implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public RegistriesDatapackGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.registries = registries;
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return this.registries
            .thenCompose(
                provider -> {
                    DynamicOps<JsonElement> dynamicOps = RegistryOps.create(JsonOps.INSTANCE, provider);
                    return CompletableFuture.allOf(
                        RegistryDataLoader.WORLDGEN_REGISTRIES
                            .stream()
                            .flatMap(
                                registryData -> this.dumpRegistryCap(output, provider, dynamicOps, (RegistryDataLoader.RegistryData<?>)registryData).stream()
                            )
                            .toArray(CompletableFuture[]::new)
                    );
                }
            );
    }

    private <T> Optional<CompletableFuture<?>> dumpRegistryCap(
        CachedOutput output, HolderLookup.Provider registries, DynamicOps<JsonElement> dynamicOps, RegistryDataLoader.RegistryData<T> registryData
    ) {
        ResourceKey<? extends Registry<T>> resourceKey = registryData.key();
        return registries.lookup(resourceKey)
            .map(
                registryLookup -> {
                    PackOutput.PathProvider pathProvider = this.output.createPathProvider(PackOutput.Target.DATA_PACK, resourceKey.location().getPath());
                    return CompletableFuture.allOf(
                        registryLookup.listElements()
                            .map(
                                reference -> dumpValue(
                                    pathProvider.json(reference.key().location()), output, dynamicOps, registryData.elementCodec(), reference.value()
                                )
                            )
                            .toArray(CompletableFuture[]::new)
                    );
                }
            );
    }

    private static <E> CompletableFuture<?> dumpValue(Path valuePath, CachedOutput output, DynamicOps<JsonElement> dynamicOps, Encoder<E> encoder, E object) {
        Optional<JsonElement> optional = encoder.encodeStart(dynamicOps, object)
            .resultOrPartial(string -> LOGGER.error("Couldn't serialize element {}: {}", valuePath, string));
        return optional.isPresent() ? DataProvider.saveStable(output, optional.get(), valuePath) : CompletableFuture.completedFuture(null);
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public final String getName() {
        return "Registries";
    }
}

