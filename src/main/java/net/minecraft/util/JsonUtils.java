package net.minecraft.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

public class JsonUtils {
    @Environment(EnvType.CLIENT)
    public static boolean hasString(JsonObject var0, String var1) {
        return !hasJsonPrimitive(var0, var1) ? false : var0.getAsJsonPrimitive(var1).isString();
    }

    @Environment(EnvType.CLIENT)
    public static boolean isString(JsonElement var0) {
        return !var0.isJsonPrimitive() ? false : var0.getAsJsonPrimitive().isString();
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasBoolean(JsonObject var0, String var1) {
        return !hasJsonPrimitive(var0, var1) ? false : var0.getAsJsonPrimitive(var1).isBoolean();
    }

    public static boolean hasJsonArray(JsonObject var0, String var1) {
        return !hasElement(var0, var1) ? false : var0.get(var1).isJsonArray();
    }

    public static boolean hasElement(JsonObject var0, String var1) {
        return var0 == null ? false : var0.get(var1) != null;
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasJsonPrimitive(JsonObject var0, String var1) {
        return !hasElement(var0, var1) ? false : var0.get(var1).isJsonPrimitive();
    }

    public static String asString(JsonElement var0, String var1) {
        if (var0.isJsonPrimitive()) {
            return var0.getAsString();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a string, was " + getType(var0));
        }
    }

    public static String getString(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asString(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a string");
        }
    }

    @Environment(EnvType.CLIENT)
    public static String getStringOrDefault(JsonObject var0, String var1, String var2) {
        return var0.has(var1) ? asString(var0.get(var1), var1) : var2;
    }

    public static boolean asBoolean(JsonElement var0, String var1) {
        if (var0.isJsonPrimitive()) {
            return var0.getAsBoolean();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a Boolean, was " + getType(var0));
        }
    }

    public static boolean getBooleanOrDefault(JsonObject var0, String var1, boolean var2) {
        return var0.has(var1) ? asBoolean(var0.get(var1), var1) : var2;
    }

    @Environment(EnvType.CLIENT)
    public static boolean getBoolean(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asBoolean(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a Boolean");
        }
    }

    public static float asFloat(JsonElement var0, String var1) {
        if (var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isNumber()) {
            return var0.getAsFloat();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a Float, was " + getType(var0));
        }
    }

    public static float getFloatOrDefault(JsonObject var0, String var1, float var2) {
        return var0.has(var1) ? asFloat(var0.get(var1), var1) : var2;
    }

    @Environment(EnvType.CLIENT)
    public static float getFloat(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asFloat(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a Float");
        }
    }

    public static int asInteger(JsonElement var0, String var1) {
        if (var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isNumber()) {
            return var0.getAsInt();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a Int, was " + getType(var0));
        }
    }

    public static int getInteger(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asInteger(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a Int");
        }
    }

    public static int getIntegerOrDefault(JsonObject var0, String var1, int var2) {
        return var0.has(var1) ? asInteger(var0.get(var1), var1) : var2;
    }

    public static JsonObject asJsonObject(JsonElement var0, String var1) {
        if (var0.isJsonObject()) {
            return var0.getAsJsonObject();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a JsonObject, was " + getType(var0));
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonObject getJsonObject(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asJsonObject(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a JsonObject");
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonObject getJsonObjectOrDefault(JsonObject var0, String var1, JsonObject var2) {
        return var0.has(var1) ? asJsonObject(var0.get(var1), var1) : var2;
    }

    public static JsonArray asJsonArray(JsonElement var0, String var1) {
        if (var0.isJsonArray()) {
            return var0.getAsJsonArray();
        } else {
            throw new JsonSyntaxException("Expected " + var1 + " to be a JsonArray, was " + getType(var0));
        }
    }

    public static JsonArray getJsonArray(JsonObject var0, String var1) {
        if (var0.has(var1)) {
            return asJsonArray(var0.get(var1), var1);
        } else {
            throw new JsonSyntaxException("Missing " + var1 + ", expected to find a JsonArray");
        }
    }

    @Environment(EnvType.CLIENT)
    public static JsonArray getJsonArrayOrDefault(JsonObject var0, String var1, JsonArray var2) {
        return var0.has(var1) ? asJsonArray(var0.get(var1), var1) : var2;
    }

    public static String getType(JsonElement var0) {
        String var1 = StringUtils.abbreviateMiddle(String.valueOf(var0), "...", 10);
        if (var0 == null) {
            return "null (missing)";
        }

        if (var0.isJsonNull()) {
            return "null (json)";
        }

        if (var0.isJsonArray()) {
            return "an array (" + var1 + ")";
        }

        if (var0.isJsonObject()) {
            return "an object (" + var1 + ")";
        }

        if (var0.isJsonPrimitive()) {
            JsonPrimitive var2 = var0.getAsJsonPrimitive();
            if (var2.isNumber()) {
                return "a number (" + var1 + ")";
            }

            if (var2.isBoolean()) {
                return "a boolean (" + var1 + ")";
            }
        }

        return var1;
    }
}

