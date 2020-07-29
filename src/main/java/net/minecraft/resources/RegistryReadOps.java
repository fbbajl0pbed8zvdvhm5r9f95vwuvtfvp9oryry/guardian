package net.minecraft.resources;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RegistryReadOps<T> extends DelegatingOps<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ResourceManager resourceManager;
    private final RegistryAccess.RegistryHolder registryHolder;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> readCache = Maps.newIdentityHashMap();

    public static <T> RegistryReadOps<T> create(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess.RegistryHolder registryHolder) {
        RegistryReadOps<T> registryReadOps = new RegistryReadOps<>(dynamicOps, resourceManager, registryHolder);
        RegistryAccess.load(registryHolder, registryReadOps);
        return registryReadOps;
    }

    private RegistryReadOps(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess.RegistryHolder registryHolder) {
        super(dynamicOps);
        this.resourceManager = resourceManager;
        this.registryHolder = registryHolder;
    }

    protected <E> DataResult<Pair<Supplier<E>, T>> decodeElement(T object, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        Optional<WritableRegistry<E>> optional = this.registryHolder.registry(resourceKey);
        if (!optional.isPresent()) {
            return DataResult.error("Unknown registry: " + resourceKey);
        }

        WritableRegistry<E> writableRegistry = optional.get();
        DataResult<Pair<ResourceLocation, T>> dataResult = ResourceLocation.CODEC.decode(this.delegate, object);
        if (!dataResult.result().isPresent()) {
            return codec.decode(this.delegate, object).map(pairx -> pairx.mapFirst(objectx -> () -> (E)objectx));
        }

        Pair<ResourceLocation, T> pair = dataResult.result().get();
        ResourceLocation resourceLocation = pair.getFirst();
        return this.readAndRegisterElement(resourceKey, writableRegistry, codec, resourceLocation)
            .map(supplier -> Pair.of((Supplier<E>)supplier, pair.getSecond()));
    }

    public <E> DataResult<MappedRegistry<E>> decodeElements(MappedRegistry<E> mappedRegistry, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        ResourceLocation resourceLocation = resourceKey.location();
        Collection<ResourceLocation> collection = this.resourceManager.listResources(resourceLocation.getPath(), stringx -> stringx.endsWith(".json"));
        DataResult<MappedRegistry<E>> dataResult = DataResult.success(mappedRegistry, Lifecycle.stable());
        String string = resourceLocation.getPath() + "/";

        for (ResourceLocation resourceLocation2 : collection) {
            String string2 = resourceLocation2.getPath();
            if (!string2.endsWith(".json")) {
                LOGGER.warn("Skipping resource {} since it is not a json file", resourceLocation2);
            } else if (!string2.startsWith(string)) {
                LOGGER.warn("Skipping resource {} since it does not have a registry name prefix", resourceLocation2);
            } else {
                String string3 = string2.substring(string.length(), string2.length() - ".json".length());
                ResourceLocation resourceLocation3 = new ResourceLocation(resourceLocation2.getNamespace(), string3);
                dataResult = dataResult.flatMap(
                    mappedRegistryx -> this.readAndRegisterElement(resourceKey, mappedRegistryx, codec, resourceLocation3).map(supplier -> mappedRegistryx)
                );
            }
        }

        return dataResult.setPartial(mappedRegistry);
    }

    private <E> DataResult<Supplier<E>> readAndRegisterElement(
        ResourceKey<? extends Registry<E>> resourceKey, WritableRegistry<E> writableRegistry, Codec<E> codec, ResourceLocation resourceLocation
    ) {
        ResourceKey<E> resourceKey2 = ResourceKey.create(resourceKey, resourceLocation);
        RegistryReadOps.ReadCache<E> readCache = this.readCache(resourceKey);
        DataResult<Supplier<E>> dataResult = readCache.values.get(resourceKey2);
        if (dataResult != null) {
            return dataResult;
        }

        Supplier<E> supplier = Suppliers.memoize(() -> {
            E object = writableRegistry.get(resourceKey2);
            if (object == null) {
                throw new RuntimeException("Error during recursive registry parsing, element resolved too early: " + resourceKey2);
            } else {
                return (T)object;
            }
        });
        readCache.values.put(resourceKey2, DataResult.success(supplier));
        DataResult<E> dataResult2 = this.readElementFromFile(resourceKey, resourceKey2, codec);
        DataResult<E> dataResult3;
        if (dataResult2.result().isPresent()) {
            writableRegistry.registerOrOverride(resourceKey2, dataResult2.result().get());
            dataResult3 = dataResult2;
        } else {
            E object = writableRegistry.get(resourceKey2);
            if (object != null) {
                dataResult3 = DataResult.success(object, Lifecycle.stable());
            } else {
                dataResult3 = dataResult2;
            }
        }

        DataResult<Supplier<E>> dataResult6 = dataResult3.map(objectx -> () -> (E)object);
        readCache.values.put(resourceKey2, dataResult6);
        return dataResult6;
    }

    private <E> DataResult<E> readElementFromFile(ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Codec<E> codec) {
        ResourceLocation resourceLocation = resourceKey2.location();
        ResourceLocation resourceLocation2 = new ResourceLocation(
            resourceLocation.getNamespace(), resourceKey.location().getPath() + "/" + resourceLocation.getPath() + ".json"
        );

        try (
            Resource resource = this.resourceManager.getResource(resourceLocation2);
            Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
        ) {
            JsonParser jsonParser = new JsonParser();
            JsonElement jsonElement = jsonParser.parse(reader);
            return codec.parse(new RegistryReadOps<>(JsonOps.INSTANCE, this.resourceManager, this.registryHolder), jsonElement);
        } catch (IOException | JsonIOException | JsonSyntaxException exception) {
            return DataResult.error("Failed to parse " + resourceLocation2 + " file: " + exception.getMessage());
        }
    }

    private <E> RegistryReadOps.ReadCache<E> readCache(ResourceKey<? extends Registry<E>> resourceKey) {
        return (RegistryReadOps.ReadCache<E>)this.readCache.computeIfAbsent(resourceKey, resourceKeyx -> new RegistryReadOps.ReadCache());
    }

    static final class ReadCache<E> {
        private final Map<ResourceKey<E>, DataResult<Supplier<E>>> values = Maps.newIdentityHashMap();

        private ReadCache() {
        }
    }
}

