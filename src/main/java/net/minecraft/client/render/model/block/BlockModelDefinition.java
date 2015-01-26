package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition {
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModelDefinition.class, new BlockModelDefinition.Serializer())
        .registerTypeAdapter(BlockModelDefinition.Variant.class, new BlockModelDefinition.Variant.Serializer())
        .create();
    private final Map<String, BlockModelDefinition.MultiVariant> variants = Maps.newHashMap();

    public static BlockModelDefinition fromJson(Reader reader) {
        return GSON.fromJson(reader, BlockModelDefinition.class);
    }

    public BlockModelDefinition(Collection<BlockModelDefinition.MultiVariant> collection) {
        for (BlockModelDefinition.MultiVariant multiVariant : collection) {
            this.variants.put(multiVariant.name, multiVariant);
        }
    }

    public BlockModelDefinition(List<BlockModelDefinition> list) {
        for (BlockModelDefinition blockModelDefinition : list) {
            this.variants.putAll(blockModelDefinition.variants);
        }
    }

    public BlockModelDefinition.MultiVariant getVariant(String string) {
        BlockModelDefinition.MultiVariant multiVariant = this.variants.get(string);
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
        } else if (object instanceof BlockModelDefinition) {
            BlockModelDefinition blockModelDefinition = (BlockModelDefinition)object;
            return this.variants.equals(blockModelDefinition.variants);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.variants.hashCode();
    }

    @Environment(EnvType.CLIENT)
    public static class MultiVariant {
        private final String name;
        private final List<BlockModelDefinition.Variant> variants;

        public MultiVariant(String string, List<BlockModelDefinition.Variant> list) {
            this.name = string;
            this.variants = list;
        }

        public List<BlockModelDefinition.Variant> getVariants() {
            return this.variants;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof BlockModelDefinition.MultiVariant)) {
                return false;
            }

            BlockModelDefinition.MultiVariant multiVariant = (BlockModelDefinition.MultiVariant)object;
            return !this.name.equals(multiVariant.name) ? false : this.variants.equals(multiVariant.variants);
        }

        @Override
        public int hashCode() {
            int i = this.name.hashCode();
            return 31 * i + this.variants.hashCode();
        }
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
            List<BlockModelDefinition.MultiVariant> list = this.deserializeVariants(jsonDeserializationContext, jsonObject);
            return new BlockModelDefinition((Collection<BlockModelDefinition.MultiVariant>)list);
        }

        protected List<BlockModelDefinition.MultiVariant> deserializeVariants(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "variants");
            List<BlockModelDefinition.MultiVariant> list = Lists.newArrayList();

            for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                list.add(this.deserializeVariant(jsonDeserializationContext, entry));
            }

            return list;
        }

        protected BlockModelDefinition.MultiVariant deserializeVariant(JsonDeserializationContext jsonDeserializationContext, Entry<String, JsonElement> entry) {
            String string = entry.getKey();
            List<BlockModelDefinition.Variant> list = Lists.newArrayList();
            JsonElement jsonElement = entry.getValue();
            if (jsonElement.isJsonArray()) {
                for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                    list.add(jsonDeserializationContext.deserialize(jsonElement2, BlockModelDefinition.Variant.class));
                }
            } else {
                list.add(jsonDeserializationContext.deserialize(jsonElement, BlockModelDefinition.Variant.class));
            }

            return new BlockModelDefinition.MultiVariant(string, list);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Variant {
        private final Identifier location;
        private final ModelRotation rotation;
        private final boolean uvLock;
        private final int weight;

        public Variant(Identifier identifier, ModelRotation modelRotation, boolean bl, int i) {
            this.location = identifier;
            this.rotation = modelRotation;
            this.uvLock = bl;
            this.weight = i;
        }

        public Identifier getLocation() {
            return this.location;
        }

        public ModelRotation getRotation() {
            return this.rotation;
        }

        public boolean isUvLocked() {
            return this.uvLock;
        }

        public int getWeight() {
            return this.weight;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof BlockModelDefinition.Variant)) {
                return false;
            }

            BlockModelDefinition.Variant variant = (BlockModelDefinition.Variant)object;
            return this.location.equals(variant.location) && this.rotation == variant.rotation && this.uvLock == variant.uvLock;
        }

        @Override
        public int hashCode() {
            int i = this.location.hashCode();
            i = 31 * i + (this.rotation != null ? this.rotation.hashCode() : 0);
            return 31 * i + (this.uvLock ? 1 : 0);
        }

        @Environment(EnvType.CLIENT)
        public static class Serializer implements JsonDeserializer<BlockModelDefinition.Variant> {
            public BlockModelDefinition.Variant deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                String string = this.deserializePath(jsonObject);
                ModelRotation modelRotation = this.deserializeRotation(jsonObject);
                boolean bl = this.deserializeUvLock(jsonObject);
                int i = this.deserializeWeight(jsonObject);
                return new BlockModelDefinition.Variant(this.getLocation(string), modelRotation, bl, i);
            }

            private Identifier getLocation(String string) {
                Identifier identifier = new Identifier(string);
                return new Identifier(identifier.getNamespace(), "block/" + identifier.getPath());
            }

            private boolean deserializeUvLock(JsonObject jsonObject) {
                return JsonUtils.getBooleanOrDefault(jsonObject, "uvlock", false);
            }

            protected ModelRotation deserializeRotation(JsonObject jsonObject) {
                int i = JsonUtils.getIntegerOrDefault(jsonObject, "x", 0);
                int j = JsonUtils.getIntegerOrDefault(jsonObject, "y", 0);
                ModelRotation modelRotation = ModelRotation.by(i, j);
                if (modelRotation == null) {
                    throw new JsonParseException("Invalid BlockModelRotation x: " + i + ", y: " + j);
                } else {
                    return modelRotation;
                }
            }

            protected String deserializePath(JsonObject jsonObject) {
                return JsonUtils.getString(jsonObject, "model");
            }

            protected int deserializeWeight(JsonObject jsonObject) {
                return JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
            }
        }
    }
}

