package net.minecraft.client.render.model.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition {
    @VisibleForTesting
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModelDefinition.class, new BlockModelDefinition.Serializer())
        .registerTypeAdapter(Variant.class, new Variant.Serializer())
        .registerTypeAdapter(MultiVariant.class, new MultiVariant.Serializer())
        .registerTypeAdapter(MultiPart.class, new MultiPart.Serializer())
        .registerTypeAdapter(Selector.class, new Selector.Serializer())
        .create();
    private final Map<String, MultiVariant> variants = Maps.newHashMap();
    private MultiPart multiPart;

    public static BlockModelDefinition fromJson(Reader reader) {
        return JsonUtils.fromJson(GSON, reader, BlockModelDefinition.class);
    }

    public BlockModelDefinition(Map<String, MultiVariant> map, MultiPart multiPart) {
        this.multiPart = multiPart;
        this.variants.putAll(map);
    }

    public BlockModelDefinition(List<BlockModelDefinition> list) {
        BlockModelDefinition blockModelDefinition = null;

        for (BlockModelDefinition blockModelDefinition2 : list) {
            if (blockModelDefinition2.hasMultiPart()) {
                this.variants.clear();
                blockModelDefinition = blockModelDefinition2;
            }

            this.variants.putAll(blockModelDefinition2.variants);
        }

        if (blockModelDefinition != null) {
            this.multiPart = blockModelDefinition.multiPart;
        }
    }

    public boolean hasVariant(String string) {
        return this.variants.get(string) != null;
    }

    public MultiVariant getVariant(String string) {
        MultiVariant multiVariant = this.variants.get(string);
        if (multiVariant == null) {
            throw new BlockModelDefinition.NoSuchVariantException();
        } else {
            return multiVariant;
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object instanceof BlockModelDefinition) {
            BlockModelDefinition blockModelDefinition = (BlockModelDefinition)object;
            if (this.variants.equals(blockModelDefinition.variants)) {
                return this.hasMultiPart() ? this.multiPart.equals(blockModelDefinition.multiPart) : !blockModelDefinition.hasMultiPart();
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return 31 * this.variants.hashCode() + (this.hasMultiPart() ? this.multiPart.hashCode() : 0);
    }

    public Set<MultiVariant> getMultiVariants() {
        Set<MultiVariant> set = Sets.newHashSet(this.variants.values());
        if (this.hasMultiPart()) {
            set.addAll(this.multiPart.getMultiVariants());
        }

        return set;
    }

    public boolean hasMultiPart() {
        return this.multiPart != null;
    }

    public MultiPart getMultiPart() {
        return this.multiPart;
    }

    @Environment(EnvType.CLIENT)
    public class NoSuchVariantException extends RuntimeException {
        protected NoSuchVariantException() {
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<BlockModelDefinition> {
        public BlockModelDefinition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            Map<String, MultiVariant> map = this.deserializeVariants(jsonDeserializationContext, jsonObject);
            MultiPart multiPart = this.deserializeMultiPart(jsonDeserializationContext, jsonObject);
            if (!map.isEmpty() || multiPart != null && !multiPart.getMultiVariants().isEmpty()) {
                return new BlockModelDefinition(map, multiPart);
            } else {
                throw new JsonParseException("Neither 'variants' nor 'multipart' found");
            }
        }

        protected Map<String, MultiVariant> deserializeVariants(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            Map<String, MultiVariant> map = Maps.newHashMap();
            if (jsonObject.has("variants")) {
                JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "variants");

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    map.put(entry.getKey(), jsonDeserializationContext.deserialize(entry.getValue(), MultiVariant.class));
                }
            }

            return map;
        }

        @Nullable
        protected MultiPart deserializeMultiPart(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            if (!jsonObject.has("multipart")) {
                return null;
            }

            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "multipart");
            return jsonDeserializationContext.deserialize(jsonArray, MultiPart.class);
        }
    }
}

