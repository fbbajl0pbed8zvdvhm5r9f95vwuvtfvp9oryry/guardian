package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record BlockElement(
    Vector3fc from, Vector3fc to, Map<Direction, BlockElementFace> faces, @Nullable BlockElementRotation rotation, boolean shade, int lightEmission
) {
    private static final boolean DEFAULT_RESCALE = false;
    private static final float MIN_EXTENT = -16.0F;
    private static final float MAX_EXTENT = 32.0F;

    public BlockElement(final Vector3fc from, final Vector3fc to, final Map<Direction, BlockElementFace> faces) {
        this(from, to, faces, null, true, 0);
    }

    @Environment(EnvType.CLIENT)
    protected static class Deserializer implements JsonDeserializer<BlockElement> {
        private static final boolean DEFAULT_SHADE = true;
        private static final int DEFAULT_LIGHT_EMISSION = 0;

        public BlockElement deserialize(final JsonElement json, final Type typeOfT, final JsonDeserializationContext context) throws JsonParseException {
            JsonObject object = json.getAsJsonObject();
            Vector3f from = this.getFrom(object);
            Vector3f to = this.getTo(object);
            BlockElementRotation rotation = this.getRotation(object);
            Map<Direction, BlockElementFace> faces = this.getFaces(context, object);
            if (object.has("shade") && !GsonHelper.isBooleanValue(object, "shade")) {
                throw new JsonParseException("Expected shade to be a Boolean");
            }

            boolean shade = GsonHelper.getAsBoolean(object, "shade", true);
            int lightEmission = 0;
            if (object.has("light_emission")) {
                boolean isNumber = GsonHelper.isNumberValue(object, "light_emission");
                if (isNumber) {
                    lightEmission = GsonHelper.getAsInt(object, "light_emission");
                }

                if (!isNumber || lightEmission < 0 || lightEmission > 15) {
                    throw new JsonParseException("Expected light_emission to be an Integer between (inclusive) 0 and 15");
                }
            }

            return new BlockElement(from, to, faces, rotation, shade, lightEmission);
        }

        private @Nullable BlockElementRotation getRotation(final JsonObject object) {
            BlockElementRotation rotation = null;
            if (object.has("rotation")) {
                JsonObject rotationObject = GsonHelper.getAsJsonObject(object, "rotation");
                Vector3f origin = this.getVector3f(rotationObject, "origin");
                origin.mul(0.0625F);
                Direction.Axis axis = this.getAxis(rotationObject);
                float angle = this.getAngle(rotationObject);
                boolean rescale = GsonHelper.getAsBoolean(rotationObject, "rescale", false);
                rotation = new BlockElementRotation(origin, axis, angle, rescale);
            }

            return rotation;
        }

        private float getAngle(final JsonObject object) {
            float angle = GsonHelper.getAsFloat(object, "angle");
            if (Mth.abs(angle) > 45.0F) {
                throw new JsonParseException("Invalid rotation " + angle + " found, only values in [-45,45] range allowed");
            } else {
                return angle;
            }
        }

        private Direction.Axis getAxis(final JsonObject object) {
            String axisName = GsonHelper.getAsString(object, "axis");
            Direction.Axis axis = Direction.Axis.byName(axisName.toLowerCase(Locale.ROOT));
            if (axis == null) {
                throw new JsonParseException("Invalid rotation axis: " + axisName);
            } else {
                return axis;
            }
        }

        private Map<Direction, BlockElementFace> getFaces(final JsonDeserializationContext context, final JsonObject object) {
            Map<Direction, BlockElementFace> faces = this.filterNullFromFaces(context, object);
            if (faces.isEmpty()) {
                throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
            } else {
                return faces;
            }
        }

        private Map<Direction, BlockElementFace> filterNullFromFaces(final JsonDeserializationContext context, final JsonObject object) {
            Map<Direction, BlockElementFace> result = Maps.newEnumMap(Direction.class);
            JsonObject faceObjects = GsonHelper.getAsJsonObject(object, "faces");

            for (Entry<String, JsonElement> entry : faceObjects.entrySet()) {
                Direction direction = this.getFacing(entry.getKey());
                result.put(direction, context.deserialize(entry.getValue(), BlockElementFace.class));
            }

            return result;
        }

        private Direction getFacing(final String name) {
            Direction direction = Direction.byName(name);
            if (direction == null) {
                throw new JsonParseException("Unknown facing: " + name);
            } else {
                return direction;
            }
        }

        private Vector3f getTo(final JsonObject object) {
            Vector3f to = this.getVector3f(object, "to");
            if (!(to.x() < -16.0F) && !(to.y() < -16.0F) && !(to.z() < -16.0F) && !(to.x() > 32.0F) && !(to.y() > 32.0F) && !(to.z() > 32.0F)) {
                return to;
            } else {
                throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + to);
            }
        }

        private Vector3f getFrom(final JsonObject object) {
            Vector3f from = this.getVector3f(object, "from");
            if (!(from.x() < -16.0F) && !(from.y() < -16.0F) && !(from.z() < -16.0F) && !(from.x() > 32.0F) && !(from.y() > 32.0F) && !(from.z() > 32.0F)) {
                return from;
            } else {
                throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + from);
            }
        }

        private Vector3f getVector3f(final JsonObject object, final String key) {
            JsonArray vecArray = GsonHelper.getAsJsonArray(object, key);
            if (vecArray.size() != 3) {
                throw new JsonParseException("Expected 3 " + key + " values, found: " + vecArray.size());
            }

            float[] elements = new float[3];

            for (int i = 0; i < elements.length; i++) {
                elements[i] = GsonHelper.convertToFloat(vecArray.get(i), key + "[" + i + "]");
            }

            return new Vector3f(elements[0], elements[1], elements[2]);
        }
    }
}

