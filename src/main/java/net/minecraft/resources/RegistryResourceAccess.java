package net.minecraft.resources;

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
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public interface RegistryResourceAccess {
    <E> Map<ResourceKey<E>, EntryThunk<E>> listResources(ResourceKey<? extends Registry<E>> var1);

    <E> Optional<EntryThunk<E>> getResource(ResourceKey<E> var1);

    static RegistryResourceAccess forResourceManager(final ResourceManager resourceManager) {
        return new RegistryResourceAccess() {
            private static final String JSON = ".json";

            public <E> Map<ResourceKey<E>, EntryThunk<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
                String string = registryDirPath(resourceKey.location());
                Map<ResourceKey<E>, EntryThunk<E>> map = Maps.newHashMap();
                resourceManager.listResources(string, (resourceLocation) -> {
                    return resourceLocation.getPath().endsWith(".json");
                }).forEach((resourceLocation, resourceThunk) -> {
                    String string2 = resourceLocation.getPath();
                    String string3 = string2.substring(string.length() + 1, string2.length() - ".json".length());
                    ResourceKey<E> resourceKey2 = ResourceKey.create(resourceKey, new ResourceLocation(resourceLocation.getNamespace(), string3));
                    map.put(resourceKey2, (dynamicOps, decoder) -> {
                        try {
                            Resource resource = resourceThunk.open();

                            DataResult var6;
                            try {
                                var6 = this.decodeElement(dynamicOps, decoder, resource);
                            } catch (Throwable var9) {
                                if (resource != null) {
                                    try {
                                        resource.close();
                                    } catch (Throwable var8) {
                                        var9.addSuppressed(var8);
                                    }
                                }

                                throw var9;
                            }

                            if (resource != null) {
                                resource.close();
                            }

                            return var6;
                        } catch (JsonIOException | JsonSyntaxException | IOException var10) {
                            return DataResult.error("Failed to parse " + resourceLocation + " file: " + var10.getMessage());
                        }
                    });
                });
                return map;
            }

            public <E> Optional<EntryThunk<E>> getResource(ResourceKey<E> resourceKey) {
                ResourceLocation resourceLocation = elementPath(resourceKey);
                return !resourceManager.hasResource(resourceLocation) ? Optional.empty() : Optional.of((dynamicOps, decoder) -> {
                    try {
                        Resource resource = resourceManager.getResource(resourceLocation);

                        DataResult var6;
                        try {
                            var6 = this.decodeElement(dynamicOps, decoder, resource);
                        } catch (Throwable var9) {
                            if (resource != null) {
                                try {
                                    resource.close();
                                } catch (Throwable var8) {
                                    var9.addSuppressed(var8);
                                }
                            }

                            throw var9;
                        }

                        if (resource != null) {
                            resource.close();
                        }

                        return var6;
                    } catch (JsonIOException | JsonSyntaxException | IOException var10) {
                        return DataResult.error("Failed to parse " + resourceLocation + " file: " + var10.getMessage());
                    }
                });
            }

            private <E> DataResult<ParsedEntry<E>> decodeElement(DynamicOps<JsonElement> dynamicOps, Decoder<E> decoder, Resource resource) throws IOException {
                Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);

                DataResult var6;
                try {
                    JsonElement jsonElement = JsonParser.parseReader((Reader)reader);
                    var6 = decoder.parse(dynamicOps, jsonElement).map(ParsedEntry::createWithoutId);
                } catch (Throwable var8) {
                    try {
                        reader.close();
                    } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                    }

                    throw var8;
                }

                reader.close();
                return var6;
            }

            private static String registryDirPath(ResourceLocation resourceLocation) {
                return resourceLocation.getPath();
            }

            private static <E> ResourceLocation elementPath(ResourceKey<E> resourceKey) {
                String var10002 = resourceKey.location().getNamespace();
                String var10003 = registryDirPath(resourceKey.registry());
                return new ResourceLocation(var10002, var10003 + "/" + resourceKey.location().getPath() + ".json");
            }

            public String toString() {
                return "ResourceAccess[" + resourceManager + "]";
            }
        };
    }

    public static final class InMemoryStorage implements RegistryResourceAccess {
        private static final Logger LOGGER = LogUtils.getLogger();
        private final Map<ResourceKey<?>, Entry> entries = Maps.newIdentityHashMap();

        public <E> void add(RegistryAccess registryAccess, ResourceKey<E> resourceKey, Encoder<E> encoder, int i, E object, Lifecycle lifecycle) {
            DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryOps.create(JsonOps.INSTANCE, registryAccess), object);
            Optional<DataResult.PartialResult<JsonElement>> optional = dataResult.error();
            if (optional.isPresent()) {
                LOGGER.error((String)"Error adding element: {}", (Object)((DataResult.PartialResult)optional.get()).message());
            } else {
                this.entries.put(resourceKey, new Entry((JsonElement)dataResult.result().get(), i, lifecycle));
            }

        }

        public <E> Map<ResourceKey<E>, EntryThunk<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
            return (Map)this.entries.entrySet().stream().filter((entry) -> {
                return ((ResourceKey)entry.getKey()).isFor(resourceKey);
            }).collect(Collectors.toMap((entry) -> {
                return (ResourceKey)entry.getKey();
            }, (entry) -> {
                Entry var10000 = (Entry)entry.getValue();
                Objects.requireNonNull(var10000);
                return var10000::parse;
            }));
        }

        public <E> Optional<EntryThunk<E>> getResource(ResourceKey<E> resourceKey) {
            Entry entry = (Entry)this.entries.get(resourceKey);
            if (entry == null) {
                DataResult<ParsedEntry<E>> dataResult = DataResult.error("Unknown element: " + resourceKey);
                return Optional.of((dynamicOps, decoder) -> {
                    return dataResult;
                });
            } else {
                Objects.requireNonNull(entry);
                return Optional.of(entry::parse);
            }
        }

        private static record Entry(JsonElement data, int id, Lifecycle lifecycle) {
            Entry(JsonElement jsonElement, int i, Lifecycle lifecycle) {
                this.data = jsonElement;
                this.id = i;
                this.lifecycle = lifecycle;
            }

            public <E> DataResult<ParsedEntry<E>> parse(DynamicOps<JsonElement> dynamicOps, Decoder<E> decoder) {
                return decoder.parse(dynamicOps, this.data).setLifecycle(this.lifecycle).map((object) -> {
                    return RegistryResourceAccess.ParsedEntry.createWithId(object, this.id);
                });
            }

            public JsonElement data() {
                return this.data;
            }

            public int id() {
                return this.id;
            }

            public Lifecycle lifecycle() {
                return this.lifecycle;
            }
        }
    }

    @FunctionalInterface
    public interface EntryThunk<E> {
        DataResult<ParsedEntry<E>> parseElement(DynamicOps<JsonElement> var1, Decoder<E> var2);
    }

    public static record ParsedEntry<E>(E value, OptionalInt fixedId) {
        public ParsedEntry(E object, OptionalInt optionalInt) {
            this.value = object;
            this.fixedId = optionalInt;
        }

        public static <E> ParsedEntry<E> createWithoutId(E object) {
            return new ParsedEntry(object, OptionalInt.empty());
        }

        public static <E> ParsedEntry<E> createWithId(E object, int i) {
            return new ParsedEntry(object, OptionalInt.of(i));
        }

        public E value() {
            return this.value;
        }

        public OptionalInt fixedId() {
            return this.fixedId;
        }
    }
}

