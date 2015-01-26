package net.minecraft.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

public class JsonHelper {
    @Environment(EnvType.CLIENT)
    public static boolean hasString(JsonObject object, String element) {
        return !hasPrimitive(object, element) ? false : object.getAsJsonPrimitive(element).isString();
    }

    @Environment(EnvType.CLIENT)
    public static boolean isString(JsonElement element) {
        return !element.isJsonPrimitive() ? false : element.getAsJsonPrimitive().isString();
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasBoolean(JsonObject object, String element) {
        return !hasPrimitive(object, element) ? false : object.getAsJsonPrimitive(element).isBoolean();
    }

    public static boolean hasArray(JsonObject object, String element) {
        return !hasElement(object, element) ? false : object.get(element).isJsonArray();
    }

    public static boolean hasElement(JsonObject object, String element) {
        return object == null ? false : object.get(element) != null;
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasPrimitive(JsonObject object, String element) {
        return !hasElement(object, element) ? false : object.get(element).isJsonPrimitive();
    }

    public static String asString(JsonElement element, String name) {
        if (element.isJsonPrimitive()) {
            return element.getAsString();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a string, was " + getType(element));
        }
    }

    public static String getString(JsonObject object, String element) {
        if (object.has(element)) {
            return asString(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a string");
        }
    }

    @Environment(EnvType.CLIENT)
    public static String getString(JsonObject object, String element, String defaultStr) {
        return object.has(element) ? asString(object.get(element), element) : defaultStr;
    }

    public static boolean asBoolean(JsonElement element, String name) {
        if (element.isJsonPrimitive()) {
            return element.getAsBoolean();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a Boolean, was " + getType(element));
        }
    }

    public static boolean getBoolean(JsonObject object, String element, boolean defaultBoolean) {
        return object.has(element) ? asBoolean(object.get(element), element) : defaultBoolean;
    }

    @Environment(EnvType.CLIENT)
    public static boolean getBoolean(JsonObject object, String element) {
        if (object.has(element)) {
            return asBoolean(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a Boolean");
        }
    }

    public static float asFloat(JsonElement element, String name) {
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsFloat();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a Float, was " + getType(element));
        }
    }

    public static float getFloat(JsonObject object, String element, float defaultFloat) {
        return object.has(element) ? asFloat(object.get(element), element) : defaultFloat;
    }

    @Environment(EnvType.CLIENT)
    public static float getFloat(JsonObject object, String element) {
        if (object.has(element)) {
            return asFloat(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a Float");
        }
    }

    public static int asInt(JsonElement element, String name) {
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsInt();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a Int, was " + getType(element));
        }
    }

    public static int getInt(JsonObject object, String element) {
        if (object.has(element)) {
            return asInt(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a Int");
        }
    }

    public static int getInt(JsonObject object, String element, int defaultInt) {
        return object.has(element) ? asInt(object.get(element), element) : defaultInt;
    }

    public static JsonObject asObject(JsonElement element, String name) {
        if (element.isJsonObject()) {
            return element.getAsJsonObject();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a JsonObject, was " + getType(element));
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonObject getObject(JsonObject object, String element) {
        if (object.has(element)) {
            return asObject(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a JsonObject");
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonObject getObject(JsonObject object, String element, JsonObject defaultObject) {
        return object.has(element) ? asObject(object.get(element), element) : defaultObject;
    }

    public static JsonArray asArray(JsonElement element, String name) {
        if (element.isJsonArray()) {
            return element.getAsJsonArray();
        } else {
            throw new JsonSyntaxException("Expected " + name + " to be a JsonArray, was " + getType(element));
        }
    }

    public static JsonArray getArray(JsonObject object, String element) {
        if (object.has(element)) {
            return asArray(object.get(element), element);
        } else {
            throw new JsonSyntaxException("Missing " + element + ", expected to find a JsonArray");
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonArray getArray(JsonObject object, String name, JsonArray defaultArray) {
        return object.has(name) ? asArray(object.get(name), name) : defaultArray;
    }

    public static String getType(JsonElement element) {
        String string = StringUtils.abbreviateMiddle(String.valueOf(element), "...", 10);
        if (element == null) {
            return "null (missing)";
        }

        if (element.isJsonNull()) {
            return "null (json)";
        }

        if (element.isJsonArray()) {
            return "an array (" + string + ")";
        }

        if (element.isJsonObject()) {
            return "an object (" + string + ")";
        }

        if (element.isJsonPrimitive()) {
            JsonPrimitive jsonPrimitive = element.getAsJsonPrimitive();
            if (jsonPrimitive.isNumber()) {
                return "a number (" + string + ")";
            }

            if (jsonPrimitive.isBoolean()) {
                return "a boolean (" + string + ")";
            }
        }

        return string;
    }
}

