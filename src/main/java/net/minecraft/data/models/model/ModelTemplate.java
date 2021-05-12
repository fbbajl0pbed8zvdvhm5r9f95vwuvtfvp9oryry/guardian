package net.minecraft.data.models.model;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Streams;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class ModelTemplate {
    private final Optional<ResourceLocation> model;
    private final Set<TextureSlot> requiredSlots;
    private final Optional<String> suffix;

    public ModelTemplate(Optional<ResourceLocation> optional, Optional<String> optional2, TextureSlot... textureSlots) {
        this.model = optional;
        this.suffix = optional2;
        this.requiredSlots = ImmutableSet.copyOf((Object[])textureSlots);
    }

    public ResourceLocation create(Block block, TextureMapping textureMapping, BiConsumer<ResourceLocation, Supplier<JsonElement>> biConsumer) {
        return this.create(ModelLocationUtils.getModelLocation(block, (String)this.suffix.orElse("")), textureMapping, biConsumer);
    }

    public ResourceLocation createWithSuffix(Block block, String string, TextureMapping textureMapping, BiConsumer<ResourceLocation, Supplier<JsonElement>> biConsumer) {
        return this.create(ModelLocationUtils.getModelLocation(block, string + (String)this.suffix.orElse("")), textureMapping, biConsumer);
    }

    public ResourceLocation createWithOverride(Block block, String string, TextureMapping textureMapping, BiConsumer<ResourceLocation, Supplier<JsonElement>> biConsumer) {
        return this.create(ModelLocationUtils.getModelLocation(block, string), textureMapping, biConsumer);
    }

    public ResourceLocation create(ResourceLocation resourceLocation, TextureMapping textureMapping, BiConsumer<ResourceLocation, Supplier<JsonElement>> biConsumer) {
        Map<TextureSlot, ResourceLocation> map = this.createMap(textureMapping);
        biConsumer.accept(resourceLocation, () -> {
            JsonObject jsonObject = new JsonObject();
            this.model.ifPresent((resourceLocation) -> {
                jsonObject.addProperty("parent", resourceLocation.toString());
            });
            if (!map.isEmpty()) {
                JsonObject jsonObject2 = new JsonObject();
                map.forEach((textureSlot, resourceLocation) -> {
                    jsonObject2.addProperty(textureSlot.getId(), resourceLocation.toString());
                });
                jsonObject.add("textures", jsonObject2);
            }

            return jsonObject;
        });
        return resourceLocation;
    }

    private Map<TextureSlot, ResourceLocation> createMap(TextureMapping textureMapping) {
        Stream var10000 = Streams.concat(this.requiredSlots.stream(), textureMapping.getForced());
        Function var10001 = Function.identity();
        Objects.requireNonNull(textureMapping);
        return (Map)var10000.collect(ImmutableMap.toImmutableMap(var10001, textureMapping::get));
    }
}

