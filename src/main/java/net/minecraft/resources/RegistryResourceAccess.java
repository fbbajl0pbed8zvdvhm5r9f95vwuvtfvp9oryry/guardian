package net.minecraft.resources;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult.PartialResult;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface RegistryResourceAccess {
    <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey);

    <E> Optional<DataResult<RegistryResourceAccess.ParsedEntry<E>>> parseElement(
        DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
    );

    static RegistryResourceAccess forResourceManager(final ResourceManager resourceManager) {
        return new RegistryResourceAccess() {
            private static final String JSON = ".json";

            @Override
            public <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
                String string = registryDirPath(resourceKey);
                Set<ResourceKey<E>> set = new HashSet<>();
                resourceManager.listResources(string, stringx -> stringx.endsWith(".json")).forEach(resourceLocation -> {
                    String string2 = resourceLocation.getPath();
                    String string3 = string2.substring(string.length() + 1, string2.length() - ".json".length());
                    set.add(ResourceKey.create(resourceKey, new ResourceLocation(resourceLocation.getNamespace(), string3)));
                });
                return set;
            }

            @Override
            public <E> Optional<DataResult<RegistryResourceAccess.ParsedEntry<E>>> parseElement(
                DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
            ) {
                ResourceLocation resourceLocation = elementPath(resourceKey, resourceKey2);
                if (!resourceManager.hasResource(resourceLocation)) {
                    return Optional.empty();
                }

                try (
                    Resource resource = resourceManager.getResource(resourceLocation);
                    Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                ) {
                    JsonElement jsonElement = JsonParser.parseReader(reader);
                    return Optional.of(decoder.parse(dynamicOps, jsonElement).map(RegistryResourceAccess.ParsedEntry::createWithoutId));
                } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                    return Optional.of(DataResult.error("Failed to parse " + resourceLocation + " file: " + exception.getMessage()));
                }
            }

            private static String registryDirPath(ResourceKey<? extends Registry<?>> resourceKey) {
                return resourceKey.location().getPath();
            }

            private static <E> ResourceLocation elementPath(ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2) {
                return new ResourceLocation(
                    resourceKey2.location().getNamespace(), registryDirPath(resourceKey) + "/" + resourceKey2.location().getPath() + ".json"
                );
            }

            @Override
            public String toString() {
                return "ResourceAccess[" + resourceManager + "]";
            }
        };
    }

    final class InMemoryStorage implements RegistryResourceAccess {
        private static final Logger LOGGER = LogManager.getLogger();
        private final Map<ResourceKey<?>, RegistryResourceAccess.InMemoryStorage.Entry> entries = Maps.newIdentityHashMap();

        public <E> void add(RegistryAccess.RegistryHolder registryHolder, ResourceKey<E> resourceKey, Encoder<E> encoder, int i, E object, Lifecycle lifecycle) {
            DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryWriteOps.create(JsonOps.INSTANCE, registryHolder), object);
            Optional<PartialResult<JsonElement>> optional = dataResult.error();
            if (optional.isPresent()) {
                LOGGER.error("Error adding element: {}", optional.get().message());
            } else {
                this.entries.put(resourceKey, new RegistryResourceAccess.InMemoryStorage.Entry(dataResult.result().get(), i, lifecycle));
            }
        }

        @Override
        public <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
            return this.entries.keySet().stream().flatMap(resourceKey2 -> resourceKey2.cast(resourceKey).stream()).collect(Collectors.toList());
        }

        @Override
        public <E> Optional<DataResult<RegistryResourceAccess.ParsedEntry<E>>> parseElement(
            DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder
        ) {
            RegistryResourceAccess.InMemoryStorage.Entry entry = this.entries.get(resourceKey2);
            return entry == null
                ? Optional.of(DataResult.error("Unknown element: " + resourceKey2))
                : Optional.of(
                    decoder.parse(dynamicOps, entry.data)
                        .setLifecycle(entry.lifecycle)
                        .map(object -> RegistryResourceAccess.ParsedEntry.createWithId((E)object, entry.id))
                );
        }

        record Entry(JsonElement data, int id, Lifecycle lifecycle) {
        }
    }

    record ParsedEntry<E>(E value, OptionalInt fixedId) {
        public static <E> RegistryResourceAccess.ParsedEntry<E> createWithoutId(E object) {
            return new RegistryResourceAccess.ParsedEntry<>(object, OptionalInt.empty());
        }

        public static <E> RegistryResourceAccess.ParsedEntry<E> createWithId(E object, int i) {
            return new RegistryResourceAccess.ParsedEntry<>(object, OptionalInt.of(i));
        }
    }
}

