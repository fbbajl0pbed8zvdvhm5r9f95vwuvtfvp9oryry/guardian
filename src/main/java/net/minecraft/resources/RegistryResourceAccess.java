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
    <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> var1);

    <E> Optional<DataResult<ParsedEntry<E>>> parseElement(DynamicOps<JsonElement> var1, ResourceKey<? extends Registry<E>> var2, ResourceKey<E> var3, Decoder<E> var4);

    static RegistryResourceAccess forResourceManager(final ResourceManager resourceManager) {
        return new RegistryResourceAccess() {
            private static final String JSON = ".json";

            public <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
                String string = registryDirPath(resourceKey);
                Set<ResourceKey<E>> set = new HashSet();
                resourceManager.listResources(string, (stringx) -> {
                    return stringx.endsWith(".json");
                }).forEach((resourceLocation) -> {
                    String string2 = resourceLocation.getPath();
                    String string3 = string2.substring(string.length() + 1, string2.length() - ".json".length());
                    set.add(ResourceKey.create(resourceKey, new ResourceLocation(resourceLocation.getNamespace(), string3)));
                });
                return set;
            }

            public <E> Optional<DataResult<ParsedEntry<E>>> parseElement(DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder) {
                ResourceLocation resourceLocation = elementPath(resourceKey, resourceKey2);
                if (!resourceManager.hasResource(resourceLocation)) {
                    return Optional.empty();
                } else {
                    try {
                        Resource resource = resourceManager.getResource(resourceLocation);

                        Optional var9;
                        try {
                            Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);

                            try {
                                JsonElement jsonElement = JsonParser.parseReader((Reader)reader);
                                var9 = Optional.of(decoder.parse(dynamicOps, jsonElement).map(ParsedEntry::createWithoutId));
                            } catch (Throwable var12) {
                                try {
                                    reader.close();
                                } catch (Throwable var11) {
                                    var12.addSuppressed(var11);
                                }

                                throw var12;
                            }

                            reader.close();
                        } catch (Throwable var13) {
                            if (resource != null) {
                                try {
                                    resource.close();
                                } catch (Throwable var10) {
                                    var13.addSuppressed(var10);
                                }
                            }

                            throw var13;
                        }

                        if (resource != null) {
                            resource.close();
                        }

                        return var9;
                    } catch (JsonIOException | JsonSyntaxException | IOException var14) {
                        return Optional.of(DataResult.error("Failed to parse " + resourceLocation + " file: " + var14.getMessage()));
                    }
                }
            }

            private static String registryDirPath(ResourceKey<? extends Registry<?>> resourceKey) {
                return resourceKey.location().getPath();
            }

            private static <E> ResourceLocation elementPath(ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2) {
                String var10002 = resourceKey2.location().getNamespace();
                String var10003 = registryDirPath(resourceKey);
                return new ResourceLocation(var10002, var10003 + "/" + resourceKey2.location().getPath() + ".json");
            }

            public String toString() {
                return "ResourceAccess[" + resourceManager + "]";
            }
        };
    }

    public static final class InMemoryStorage implements RegistryResourceAccess {
        private static final Logger LOGGER = LogManager.getLogger();
        private final Map<ResourceKey<?>, Entry> entries = Maps.newIdentityHashMap();

        public <E> void add(RegistryAccess.RegistryHolder registryHolder, ResourceKey<E> resourceKey, Encoder<E> encoder, int i, E object, Lifecycle lifecycle) {
            DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryWriteOps.create(JsonOps.INSTANCE, registryHolder), object);
            Optional<DataResult.PartialResult<JsonElement>> optional = dataResult.error();
            if (optional.isPresent()) {
                LOGGER.error((String)"Error adding element: {}", (Object)((DataResult.PartialResult)optional.get()).message());
            } else {
                this.entries.put(resourceKey, new Entry((JsonElement)dataResult.result().get(), i, lifecycle));
            }

        }

        public <E> Collection<ResourceKey<E>> listResources(ResourceKey<? extends Registry<E>> resourceKey) {
            return (Collection)this.entries.keySet().stream().flatMap((resourceKey2) -> {
                return resourceKey2.cast(resourceKey).stream();
            }).collect(Collectors.toList());
        }

        public <E> Optional<DataResult<ParsedEntry<E>>> parseElement(DynamicOps<JsonElement> dynamicOps, ResourceKey<? extends Registry<E>> resourceKey, ResourceKey<E> resourceKey2, Decoder<E> decoder) {
            Entry entry = (Entry)this.entries.get(resourceKey2);
            return entry == null ? Optional.of(DataResult.error("Unknown element: " + resourceKey2)) : Optional.of(decoder.parse(dynamicOps, entry.data).setLifecycle(entry.lifecycle).map((object) -> {
                return RegistryResourceAccess.ParsedEntry.createWithId(object, entry.id);
            }));
        }

        private static record Entry(JsonElement data, int id, Lifecycle lifecycle) {
            Entry(JsonElement jsonElement, int i, Lifecycle lifecycle) {
                this.data = jsonElement;
                this.id = i;
                this.lifecycle = lifecycle;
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

