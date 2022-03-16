package net.minecraft.util.dynamic;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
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
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import org.slf4j.Logger;

public interface EntryLoader {
    /**
     * @return A collection of file Identifiers of all known entries of the given registry.
     * Note that these are file Identifiers for use in a resource manager, not the logical names of the entries.
     */
    <E> Map<RegistryKey<E>, EntryLoader.Parseable<E>> getKnownEntryPaths(RegistryKey<? extends Registry<E>> key);

    <E> Optional<EntryLoader.Parseable<E>> createParseable(RegistryKey<E> key);

    static EntryLoader resourceBacked(final ResourceManager resourceManager) {
        return new EntryLoader() {
            private static final String JSON = ".json";

            @Override
            public <E> Map<RegistryKey<E>, EntryLoader.Parseable<E>> getKnownEntryPaths(RegistryKey<? extends Registry<E>> key) {
                String string = getPath(key.getValue());
                Map<RegistryKey<E>, EntryLoader.Parseable<E>> map = Maps.newHashMap();
                resourceManager.findResources(string, id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
                    String string2 = id.getPath();
                    String string3 = string2.substring(string.length() + 1, string2.length() - ".json".length());
                    RegistryKey<E> registryKey2 = RegistryKey.of(key, new Identifier(id.getNamespace(), string3));
                    map.put(registryKey2, (jsonOps, decoder) -> {
                        try (Resource resource = resourceRef.open()) {
                            return this.parse(jsonOps, decoder, resource);
                        } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                            return DataResult.error("Failed to parse " + id + " file: " + exception.getMessage());
                        }
                    });
                });
                return map;
            }

            @Override
            public <E> Optional<EntryLoader.Parseable<E>> createParseable(RegistryKey<E> key) {
                Identifier identifier = createId(key);
                return !resourceManager.containsResource(identifier) ? Optional.empty() : Optional.of((jsonOps, decoder) -> {
                    try (Resource resource = resourceManager.getResource(identifier)) {
                        return this.parse(jsonOps, decoder, resource);
                    } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                        return DataResult.error("Failed to parse " + identifier + " file: " + exception.getMessage());
                    }
                });
            }

            private <E> DataResult<EntryLoader.Entry<E>> parse(DynamicOps<JsonElement> jsonOps, Decoder<E> decoder, Resource resource) throws IOException {
                try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                    JsonElement jsonElement = JsonParser.parseReader(reader);
                    return decoder.parse(jsonOps, jsonElement).map(EntryLoader.Entry::of);
                }
            }

            private static String getPath(Identifier id) {
                return id.getPath();
            }

            private static <E> Identifier createId(RegistryKey<E> rootKey) {
                return new Identifier(rootKey.getValue().getNamespace(), getPath(rootKey.getRegistry()) + "/" + rootKey.getValue().getPath() + ".json");
            }

            @Override
            public String toString() {
                return "ResourceAccess[" + resourceManager + "]";
            }
        };
    }

    record Entry<E>(E value, OptionalInt fixedId) {
        public static <E> EntryLoader.Entry<E> of(E value) {
            return new EntryLoader.Entry<>(value, OptionalInt.empty());
        }

        public static <E> EntryLoader.Entry<E> of(E value, int id) {
            return new EntryLoader.Entry<>(value, OptionalInt.of(id));
        }
    }

    final class Impl implements EntryLoader {
        private static final Logger LOGGER = LogUtils.getLogger();
        private final Map<RegistryKey<?>, EntryLoader.Impl.Element> values = Maps.newIdentityHashMap();

        public <E> void add(DynamicRegistryManager registryManager, RegistryKey<E> key, Encoder<E> encoder, int rawId, E entry, Lifecycle lifecycle) {
            DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryOps.of(JsonOps.INSTANCE, registryManager), entry);
            Optional<PartialResult<JsonElement>> optional = dataResult.error();
            if (optional.isPresent()) {
                LOGGER.error("Error adding element: {}", optional.get().message());
            } else {
                this.values.put(key, new EntryLoader.Impl.Element(dataResult.result().get(), rawId, lifecycle));
            }
        }

        @Override
        public <E> Map<RegistryKey<E>, EntryLoader.Parseable<E>> getKnownEntryPaths(RegistryKey<? extends Registry<E>> key) {
            return this.values
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().isOf(key))
                .collect(Collectors.toMap(entry -> (RegistryKey<E>)entry.getKey(), entry -> entry.getValue()::parse));
        }

        @Override
        public <E> Optional<EntryLoader.Parseable<E>> createParseable(RegistryKey<E> key) {
            EntryLoader.Impl.Element element = this.values.get(key);
            if (element == null) {
                DataResult<EntryLoader.Entry<E>> dataResult = DataResult.error("Unknown element: " + key);
                return Optional.of((jsonOps, decoder) -> dataResult);
            } else {
                return Optional.of(element::parse);
            }
        }

        record Element(JsonElement data, int id, Lifecycle lifecycle) {
            public <E> DataResult<EntryLoader.Entry<E>> parse(DynamicOps<JsonElement> jsonOps, Decoder<E> decoder) {
                return decoder.parse(jsonOps, this.data).setLifecycle(this.lifecycle).map(value -> EntryLoader.Entry.of((E)value, this.id));
            }
        }
    }

    @FunctionalInterface
    interface Parseable<E> {
        DataResult<EntryLoader.Entry<E>> parseElement(DynamicOps<JsonElement> jsonOps, Decoder<E> decoder);
    }
}

