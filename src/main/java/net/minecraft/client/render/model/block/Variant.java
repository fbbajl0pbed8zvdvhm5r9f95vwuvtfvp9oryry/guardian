package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class Variant {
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
    public String toString() {
        return "Variant{modelLocation=" + this.location + ", rotation=" + this.rotation + ", uvLock=" + this.uvLock + ", weight=" + this.weight + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Variant)) {
            return false;
        }

        Variant variant = (Variant)object;
        return this.location.equals(variant.location) && this.rotation == variant.rotation && this.uvLock == variant.uvLock && this.weight == variant.weight;
    }

    @Override
    public int hashCode() {
        int i = this.location.hashCode();
        i = 31 * i + this.rotation.hashCode();
        i = 31 * i + Boolean.valueOf(this.uvLock).hashCode();
        return 31 * i + this.weight;
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<Variant> {
        public Variant deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            String string = this.deserializePath(jsonObject);
            ModelRotation modelRotation = this.deserializeRotation(jsonObject);
            boolean bl = this.deserializeUvLock(jsonObject);
            int i = this.deserializeWeight(jsonObject);
            return new Variant(this.getLocation(string), modelRotation, bl, i);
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
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
            if (i < 1) {
                throw new JsonParseException("Invalid weight " + i + " found, expected integer >= 1");
            } else {
                return i;
            }
        }
    }
}

