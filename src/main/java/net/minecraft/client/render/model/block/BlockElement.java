package net.minecraft.client.render.model.block;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Vector3f;
import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BlockElement {
    public final Vector3f from;
    public final Vector3f to;
    public final Map<Direction, BlockElementFace> faces;
    public final BlockElementRotation rotation;
    public final boolean shade;

    public BlockElement(
        Vector3f vector3f, Vector3f vector3f2, Map<Direction, BlockElementFace> map, @Nullable BlockElementRotation blockElementRotation, boolean bl
    ) {
        this.from = vector3f;
        this.to = vector3f2;
        this.faces = map;
        this.rotation = blockElementRotation;
        this.shade = bl;
        this.init();
    }

    private void init() {
        for (Entry<Direction, BlockElementFace> entry : this.faces.entrySet()) {
            float[] fs = this.getTextureCoords(entry.getKey());
            entry.getValue().textureCoords.setCoordinates(fs);
        }
    }

    private float[] getTextureCoords(Direction direction) {
        switch (direction) {
            case DOWN:
                return new float[]{this.from.x(), 16.0F - this.to.z(), this.to.x(), 16.0F - this.from.z()};
            case UP:
                return new float[]{this.from.x(), this.from.z(), this.to.x(), this.to.z()};
            case NORTH:
            default:
                return new float[]{16.0F - this.to.x(), 16.0F - this.to.y(), 16.0F - this.from.x(), 16.0F - this.from.y()};
            case SOUTH:
                return new float[]{this.from.x(), 16.0F - this.to.y(), this.to.x(), 16.0F - this.from.y()};
            case WEST:
                return new float[]{this.from.z(), 16.0F - this.to.y(), this.to.z(), 16.0F - this.from.y()};
            case EAST:
                return new float[]{16.0F - this.to.z(), 16.0F - this.to.y(), 16.0F - this.from.z(), 16.0F - this.from.y()};
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<BlockElement> {
        protected Serializer() {
        }

        public BlockElement deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            Vector3f vector3f = this.deserializeFrom(jsonObject);
            Vector3f vector3f2 = this.deserializeTo(jsonObject);
            BlockElementRotation blockElementRotation = this.deserializeRotation(jsonObject);
            Map<Direction, BlockElementFace> map = this.deserializeFaces(jsonDeserializationContext, jsonObject);
            if (jsonObject.has("shade") && !JsonUtils.hasBoolean(jsonObject, "shade")) {
                throw new JsonParseException("Expected shade to be a Boolean");
            }

            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "shade", true);
            return new BlockElement(vector3f, vector3f2, map, blockElementRotation, bl);
        }

        @Nullable
        private BlockElementRotation deserializeRotation(JsonObject jsonObject) {
            BlockElementRotation blockElementRotation = null;
            if (jsonObject.has("rotation")) {
                JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "rotation");
                Vector3f vector3f = this.deserializeVector3f(jsonObject2, "origin");
                vector3f.mul(0.0625F);
                Direction.Axis axis = this.deserializeAxis(jsonObject2);
                float f = this.deserializeAngle(jsonObject2);
                boolean bl = JsonUtils.getBooleanOrDefault(jsonObject2, "rescale", false);
                blockElementRotation = new BlockElementRotation(vector3f, axis, f, bl);
            }

            return blockElementRotation;
        }

        private float deserializeAngle(JsonObject jsonObject) {
            float f = JsonUtils.getFloat(jsonObject, "angle");
            if (f != 0.0F && MathHelper.abs(f) != 22.5F && MathHelper.abs(f) != 45.0F) {
                throw new JsonParseException("Invalid rotation " + f + " found, only -45/-22.5/0/22.5/45 allowed");
            } else {
                return f;
            }
        }

        private Direction.Axis deserializeAxis(JsonObject jsonObject) {
            String string = JsonUtils.getString(jsonObject, "axis");
            Direction.Axis axis = Direction.Axis.byName(string.toLowerCase(Locale.ROOT));
            if (axis == null) {
                throw new JsonParseException("Invalid rotation axis: " + string);
            } else {
                return axis;
            }
        }

        private Map<Direction, BlockElementFace> deserializeFaces(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            Map<Direction, BlockElementFace> map = this.deserializeFacesFilterNull(jsonDeserializationContext, jsonObject);
            if (map.isEmpty()) {
                throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
            } else {
                return map;
            }
        }

        private Map<Direction, BlockElementFace> deserializeFacesFilterNull(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            Map<Direction, BlockElementFace> map = Maps.newEnumMap(Direction.class);
            JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "faces");

            for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                Direction direction = this.deserializeFacing(entry.getKey());
                map.put(direction, jsonDeserializationContext.deserialize(entry.getValue(), BlockElementFace.class));
            }

            return map;
        }

        private Direction deserializeFacing(String string) {
            Direction direction = Direction.byKey(string);
            if (direction == null) {
                throw new JsonParseException("Unknown facing: " + string);
            } else {
                return direction;
            }
        }

        private Vector3f deserializeTo(JsonObject jsonObject) {
            Vector3f vector3f = this.deserializeVector3f(jsonObject, "to");
            if (!(vector3f.x() < -16.0F)
                && !(vector3f.y() < -16.0F)
                && !(vector3f.z() < -16.0F)
                && !(vector3f.x() > 32.0F)
                && !(vector3f.y() > 32.0F)
                && !(vector3f.z() > 32.0F)) {
                return vector3f;
            } else {
                throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + vector3f);
            }
        }

        private Vector3f deserializeFrom(JsonObject jsonObject) {
            Vector3f vector3f = this.deserializeVector3f(jsonObject, "from");
            if (!(vector3f.x() < -16.0F)
                && !(vector3f.y() < -16.0F)
                && !(vector3f.z() < -16.0F)
                && !(vector3f.x() > 32.0F)
                && !(vector3f.y() > 32.0F)
                && !(vector3f.z() > 32.0F)) {
                return vector3f;
            } else {
                throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + vector3f);
            }
        }

        private Vector3f deserializeVector3f(JsonObject jsonObject, String string) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, string);
            if (jsonArray.size() != 3) {
                throw new JsonParseException("Expected 3 " + string + " values, found: " + jsonArray.size());
            }

            float[] fs = new float[3];

            for (int i = 0; i < fs.length; i++) {
                fs[i] = JsonUtils.asFloat(jsonArray.get(i), string + "[" + i + "]");
            }

            return new Vector3f(fs[0], fs[1], fs[2]);
        }
    }
}

