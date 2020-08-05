package net.minecraft;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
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
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.dynamic.RegistryOps;
import net.minecraft.util.dynamic.RegistryReadingOps;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;

public interface class_5382$class_5506 {
    Collection<Identifier> method_31156(RegistryKey<? extends Registry<?>> registryKey);

    <E> DataResult<Pair<E, OptionalInt>> method_31155(
        DynamicOps<JsonElement> dynamicOps, RegistryKey<? extends Registry<E>> registryKey, RegistryKey<E> registryKey2, Decoder<E> decoder
    );

    static class_5382$class_5506 method_31154(final ResourceManager resourceManager) {
        return new class_5382$class_5506() {
            @Override
            public Collection<Identifier> method_31156(RegistryKey<? extends Registry<?>> registryKey) {
                return resourceManager.findResources(registryKey.getValue().getPath(), string -> string.endsWith(".json"));
            }

            @Override
            public <E> DataResult<Pair<E, OptionalInt>> method_31155(
                DynamicOps<JsonElement> dynamicOps, RegistryKey<? extends Registry<E>> registryKey, RegistryKey<E> registryKey2, Decoder<E> decoder
            ) {
                Identifier identifier = registryKey2.getValue();
                Identifier identifier2 = new Identifier(identifier.getNamespace(), registryKey.getValue().getPath() + "/" + identifier.getPath() + ".json");

                try (
                    Resource resource = resourceManager.getResource(identifier2);
                    Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                ) {
                    JsonParser jsonParser = new JsonParser();
                    JsonElement jsonElement = jsonParser.parse(reader);
                    return decoder.parse(dynamicOps, jsonElement).map(object -> Pair.of((E)object, OptionalInt.empty()));
                } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                    return DataResult.error("Failed to parse " + identifier2 + " file: " + exception.getMessage());
                }
            }

            @Override
            public String toString() {
                return "ResourceAccess[" + resourceManager + "]";
            }
        };
    }

    final class class_5507 implements class_5382$class_5506 {
        private final Map<RegistryKey<?>, JsonElement> field_26741 = Maps.newIdentityHashMap();
        private final Object2IntMap<RegistryKey<?>> field_26742 = new Object2IntOpenCustomHashMap<>(Util.identityHashStrategy());
        private final Map<RegistryKey<?>, Lifecycle> field_26743 = Maps.newIdentityHashMap();

        public <E> void method_31159(DynamicRegistryManager.Impl impl, RegistryKey<E> registryKey, Encoder<E> encoder, int i, E object, Lifecycle lifecycle) {
            DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryReadingOps.of(JsonOps.INSTANCE, impl), object);
            Optional<PartialResult<JsonElement>> optional = dataResult.error();
            if (optional.isPresent()) {
                RegistryOps.method_31149().error("Error adding element: {}", optional.get().message());
            } else {
                this.field_26741.put(registryKey, dataResult.result().get());
                this.field_26742.put(registryKey, i);
                this.field_26743.put(registryKey, lifecycle);
            }
        }

        @Override
        public Collection<Identifier> method_31156(RegistryKey<? extends Registry<?>> registryKey) {
            return this.field_26741
                .keySet()
                .stream()
                .filter(registryKey2 -> registryKey2.method_31163(registryKey))
                .map(
                    registryKey2 -> new Identifier(
                        registryKey2.getValue().getNamespace(), registryKey.getValue().getPath() + "/" + registryKey2.getValue().getPath() + ".json"
                    )
                )
                .collect(Collectors.toList());
        }

        @Override
        public <E> DataResult<Pair<E, OptionalInt>> method_31155(
            DynamicOps<JsonElement> dynamicOps, RegistryKey<? extends Registry<E>> registryKey, RegistryKey<E> registryKey2, Decoder<E> decoder
        ) {
            JsonElement jsonElement = this.field_26741.get(registryKey2);
            return jsonElement == null
                ? DataResult.error("Unknown element: " + registryKey2)
                : decoder.parse(dynamicOps, jsonElement)
                    .setLifecycle(this.field_26743.get(registryKey2))
                    .map(object -> Pair.of((E)object, OptionalInt.of(this.field_26742.getInt(registryKey2))));
        }
    }
}

