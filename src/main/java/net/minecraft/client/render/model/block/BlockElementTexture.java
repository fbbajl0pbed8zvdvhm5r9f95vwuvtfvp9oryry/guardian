package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockElementTexture {
    public float[] coordinates;
    public final int rotation;

    public BlockElementTexture(@Nullable float[] fs, int i) {
        this.coordinates = fs;
        this.rotation = i;
    }

    public float getU(int i) {
        if (this.coordinates == null) {
            throw new NullPointerException("uvs");
        }

        int j = this.index(i);
        return this.coordinates[j != 0 && j != 1 ? 2 : 0];
    }

    public float getV(int i) {
        if (this.coordinates == null) {
            throw new NullPointerException("uvs");
        }

        int j = this.index(i);
        return this.coordinates[j != 0 && j != 3 ? 3 : 1];
    }

    private int index(int i) {
        return (i + this.rotation / 90) % 4;
    }

    public int reverseIndex(int i) {
        return (i + 4 - this.rotation / 90) % 4;
    }

    public void setCoordinates(float[] fs) {
        if (this.coordinates == null) {
            this.coordinates = fs;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<BlockElementTexture> {
        protected Serializer() {
        }

        public BlockElementTexture deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            float[] fs = this.deserializeCoordinates(jsonObject);
            int i = this.deserializeRotation(jsonObject);
            return new BlockElementTexture(fs, i);
        }

        protected int deserializeRotation(JsonObject jsonObject) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "rotation", 0);
            if (i >= 0 && i % 90 == 0 && i / 90 <= 3) {
                return i;
            } else {
                throw new JsonParseException("Invalid rotation " + i + " found, only 0/90/180/270 allowed");
            }
        }

        @Nullable
        private float[] deserializeCoordinates(JsonObject jsonObject) {
            if (!jsonObject.has("uv")) {
                return null;
            }

            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "uv");
            if (jsonArray.size() != 4) {
                throw new JsonParseException("Expected 4 uv values, found: " + jsonArray.size());
            }

            float[] fs = new float[4];

            for (int i = 0; i < fs.length; i++) {
                fs[i] = JsonUtils.asFloat(jsonArray.get(i), "uv[" + i + "]");
            }

            return fs;
        }
    }
}

