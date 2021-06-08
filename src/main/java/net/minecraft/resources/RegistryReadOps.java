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
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult.PartialResult;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RegistryReadOps<T> extends DelegatingOps<T> {
    static final Logger LOGGER = LogManager.getLogger();
    private static final String JSON = ".json";
    private final RegistryReadOps.ResourceAccess resources;
    private final RegistryAccess registryAccess;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> readCache;
    private final RegistryReadOps<JsonElement> jsonOps;

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return createAndLoad(dynamicOps, RegistryReadOps.ResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> dynamicOps, RegistryReadOps.ResourceAccess resourceAccess, RegistryAccess registryAccess) {
        RegistryReadOps<T> registryReadOps = new RegistryReadOps<>(dynamicOps, resourceAccess, registryAccess, Maps.newIdentityHashMap());
        RegistryAccess.load(registryAccess, registryReadOps);
        return registryReadOps;
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return create(dynamicOps, RegistryReadOps.ResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> dynamicOps, RegistryReadOps.ResourceAccess resourceAccess, RegistryAccess registryAccess) {
        return new RegistryReadOps<>(dynamicOps, resourceAccess, registryAccess, Maps.newIdentityHashMap());
    }

    private RegistryReadOps(
        DynamicOps<T> dynamicOps,
        RegistryReadOps.ResourceAccess resourceAccess,
        RegistryAccess registryAccess,
        IdentityHashMap<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> identityHashMap
    ) {
        super(dynamicOps);
        this.resources = resourceAccess;
        this.registryAccess = registryAccess;
        this.readCache = identityHashMap;
        this.jsonOps = dynamicOps == JsonOps.INSTANCE ? this : new RegistryReadOps<>(JsonOps.INSTANCE, resourceAccess, registryAccess, identityHashMap);
    }

    protected <E> DataResult<Pair<Supplier<E>, T>> decodeElement(
        T input, ResourceKey<? extends Registry<E>> registryKey, Codec<E> mapCodec, boolean allowInlineDefinitions
    ) {
        Optional<WritableRegistry<E>> optional = this.registryAccess.ownedRegistry(registryKey);
        if (!optional.isPresent()) {
            return DataResult.error("Unknown registry: " + registryKey);
        }

        WritableRegistry<E> writableRegistry = optional.get();
        DataResult<Pair<ResourceLocation, T>> dataResult = ResourceLocation.CODEC.decode(this.delegate, input);
        if (!dataResult.result().isPresent()) {
            return !allowInlineDefinitions
                ? DataResult.error("Inline definitions not allowed here")
                : mapCodec.decode(this, input).map(pairx -> pairx.mapFirst(object -> () -> (E)object));
        }

        Pair<ResourceLocation, T> pair = dataResult.result().get();
        ResourceLocation resourceLocation = pair.getFirst();
        return this.readAndRegisterElement(registryKey, writableRegistry, mapCodec, resourceLocation)
            .map(supplier -> Pair.of((Supplier<E>)supplier, pair.getSecond()));
    }

    public <E> DataResult<MappedRegistry<E>> decodeElements(MappedRegistry<E> simpleRegistry, ResourceKey<? extends Registry<E>> registryKey, Codec<E> mapCodec) {
        Collection<ResourceLocation> collection = this.resources.listResources(registryKey);
        DataResult<MappedRegistry<E>> dataResult = DataResult.success(simpleRegistry, Lifecycle.stable());
        String string = registryKey.location().getPath() + "/";

        for (ResourceLocation resourceLocation : collection) {
            String string2 = resourceLocation.getPath();
            if (!string2.endsWith(".json")) {
                LOGGER.warn("Skipping resource {} since it is not a json file", resourceLocation);
            } else if (!string2.startsWith(string)) {
                LOGGER.warn("Skipping resource {} since it does not have a registry name prefix", resourceLocation);
            } else {
                String string3 = string2.substring(string.length(), string2.length() - ".json".length());
                ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), string3);
                dataResult = dataResult.flatMap(
                    mappedRegistry -> this.readAndRegisterElement(registryKey, mappedRegistry, mapCodec, resourceLocation2).map(supplier -> mappedRegistry)
                );
            }
        }

        return dataResult.setPartial(simpleRegistry);
    }

    private <E> DataResult<Supplier<E>> readAndRegisterElement(
        ResourceKey<? extends Registry<E>> registryKey, final WritableRegistry<E> mutableRegistry, Codec<E> mapCodec, ResourceLocation id
    ) {
        final ResourceKey<E> resourceKey = ResourceKey.create(registryKey, id);
        RegistryReadOps.ReadCache<E> readCache = this.readCache(registryKey);
        DataResult<Supplier<E>> dataResult = readCache.values.get(resourceKey);
        if (dataResult != null) {
            return dataResult;
        }

        Supplier<E> supplier = Suppliers.memoize(() -> {
            E object = mutableRegistry.get(resourceKey);
            if (object == null) {
                throw new RuntimeException("Error during recursive registry parsing, element resolved too early: " + resourceKey);
            } else {
                return (T)object;
            }
        });
        readCache.values.put(resourceKey, DataResult.success(supplier));
        Optional<DataResult<Pair<E, OptionalInt>>> optional = this.resources.parseElement(this.jsonOps, registryKey, resourceKey, mapCodec);
        DataResult<Supplier<E>> dataResult2;
        if (!optional.isPresent()) {
            dataResult2 = DataResult.success(new Supplier<E>() {
                @Override
                public E get() {
                    return mutableRegistry.get(resourceKey);
                }

                @Override
                public String toString() {
                    return resourceKey.toString();
                }
            }, Lifecycle.stable());
        } else {
            DataResult<Pair<E, OptionalInt>> dataResult3 = optional.get();
            Optional<Pair<E, OptionalInt>> optional2 = dataResult3.result();
            if (optional2.isPresent()) {
                Pair<E, OptionalInt> pair = optional2.get();
                mutableRegistry.registerOrOverride(pair.getSecond(), resourceKey, pair.getFirst(), dataResult3.lifecycle());
            }

            dataResult2 = dataResult3.map(pairx -> () -> mutableRegistry.get(resourceKey));
        }

        readCache.values.put(resourceKey, dataResult2);
        return dataResult2;
    }

    private <E> RegistryReadOps.ReadCache<E> readCache(ResourceKey<? extends Registry<E>> key) {
        return (RegistryReadOps.ReadCache<E>)this.readCache.computeIfAbsent(key, resourceKey -> new RegistryReadOps.ReadCache());
    }

    protected <E> DataResult<Registry<E>> registry(ResourceKey<? extends Registry<E>> registryKey) {
        return this.registryAccess
            .ownedRegistry(registryKey)
            .map(writableRegistry -> DataResult.success(writableRegistry, writableRegistry.elementsLifecycle()))
            .orElseGet(() -> DataResult.error("Unknown registry: " + registryKey));
    }

    static final class ReadCache<E> {
        final Map<ResourceKey<E>, DataResult<Supplier<E>>> values = Maps.newIdentityHashMap();
    }

    public interface ResourceAccess {
        Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey);

        <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
            DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
        );

        static RegistryReadOps.ResourceAccess forResourceManager(final ResourceManager manager) {
            return new RegistryReadOps.ResourceAccess() {
                @Override
                public Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey) {
                    return manager.listResources(registryKey.location().getPath(), string -> string.endsWith(".json"));
                }

                @Override
                public <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
                    DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
                ) {
                    ResourceLocation resourceLocation = resourceKey2.location();
                    ResourceLocation resourceLocation2 = new ResourceLocation(
                        resourceLocation.getNamespace(), resourceKey.location().getPath() + "/" + resourceLocation.getPath() + ".json"
                    );
                    if (!manager.hasResource(resourceLocation2)) {
                        return Optional.empty();
                    }

                    try (
                        Resource resource = manager.getResource(resourceLocation2);
                        Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                    ) {
                        JsonParser jsonParser = new JsonParser();
                        JsonElement jsonElement = jsonParser.parse(reader);
                        return Optional.of(decoder.parse(dynamicOps, jsonElement).map(object -> Pair.of((E)object, OptionalInt.empty())));
                    } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                        return Optional.of(DataResult.error("Failed to parse " + resourceLocation2 + " file: " + exception.getMessage()));
                    }
                }

                @Override
                public String toString() {
                    return "ResourceAccess[" + manager + "]";
                }
            };
        }

        final class MemoryMap implements RegistryReadOps.ResourceAccess {
            private final Map<ResourceKey<?>, JsonElement> data = Maps.newIdentityHashMap();
            private final Object2IntMap<ResourceKey<?>> ids = new Object2IntOpenCustomHashMap<>(Util.identityStrategy());
            private final Map<ResourceKey<?>, Lifecycle> lifecycles = Maps.newIdentityHashMap();

            public <E> void add(
                RegistryAccess.RegistryHolder dynamicRegistries, ResourceKey<E> key, Encoder<E> encoder, int id, E instance, Lifecycle lifecycle
            ) {
                DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryWriteOps.create(JsonOps.INSTANCE, dynamicRegistries), instance);
                Optional<PartialResult<JsonElement>> optional = dataResult.error();
                if (optional.isPresent()) {
                    RegistryReadOps.LOGGER.error("Error adding element: {}", optional.get().message());
                } else {
                    this.data.put(key, dataResult.result().get());
                    this.ids.put(key, id);
                    this.lifecycles.put(key, lifecycle);
                }
            }

            @Override
            public Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey) {
                return this.data
                    .keySet()
                    .stream()
                    .filter(resourceKey2 -> resourceKey2.isFor(registryKey))
                    .map(
                        resourceKey2 -> new ResourceLocation(
                            resourceKey2.location().getNamespace(), registryKey.location().getPath() + "/" + resourceKey2.location().getPath() + ".json"
                        )
                    )
                    .collect(Collectors.toList());
            }

            @Override
            public <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
                DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
            ) {
                JsonElement jsonElement = this.data.get(resourceKey2);
                return jsonElement == null
                    ? Optional.of(DataResult.error("Unknown element: " + resourceKey2))
                    : Optional.of(
                        decoder.parse(dynamicOps, jsonElement)
                            .setLifecycle(this.lifecycles.get(resourceKey2))
                            .map(object -> Pair.of((E)object, OptionalInt.of(this.ids.getInt(resourceKey2))))
                    );
            }
        }
    }
}

