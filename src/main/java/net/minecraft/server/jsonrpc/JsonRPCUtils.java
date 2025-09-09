package net.minecraft.server.jsonrpc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;

public class JsonRPCUtils {
    public static final String JSON_RPC_VERSION = "2.0";
    public static final String OPEN_RPC_VERSION = "1.3.2";

    public static JsonObject createResult(@Nullable JsonElement jsonElement, @Nullable JsonElement jsonElement2) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (jsonElement != null) {
            jsonObject.add("id", jsonElement);
        }

        if (jsonElement2 != null) {
            jsonObject.add("result", jsonElement2);
        }

        return jsonObject;
    }

    public static JsonObject createRequest(@Nullable Integer integer, String string, List<JsonElement> list) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (integer != null) {
            jsonObject.addProperty("id", integer);
        }

        jsonObject.addProperty("method", string);
        if (!list.isEmpty()) {
            JsonArray jsonArray = new JsonArray(list.size());

            for (JsonElement jsonElement : list) {
                jsonArray.add(jsonElement);
            }

            jsonObject.add("params", jsonArray);
        }

        return jsonObject;
    }

    public static JsonObject createError(@Nullable JsonElement jsonElement, String string, int i, @Nullable String string2) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (jsonElement != null) {
            jsonObject.add("id", jsonElement);
        }

        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("code", i);
        jsonObject2.addProperty("message", string);
        if (string2 != null && !string2.isBlank()) {
            jsonObject2.addProperty("data", string2);
        }

        jsonObject.add("error", jsonObject2);
        return jsonObject;
    }

    @Nullable
    public static JsonElement getRequestId(JsonObject jsonObject) {
        JsonElement jsonElement = jsonObject.get("id");
        return jsonElement == null || !GsonHelper.isNumberValue(jsonElement) && !GsonHelper.isStringValue(jsonElement) && !jsonElement.isJsonNull()
            ? null
            : jsonElement;
    }

    @Nullable
    public static String getMethodName(JsonObject jsonObject) {
        return GsonHelper.getAsString(jsonObject, "method", null);
    }

    @Nullable
    public static JsonElement getParams(JsonObject jsonObject) {
        return jsonObject.get("params");
    }

    @Nullable
    public static JsonElement getResult(JsonObject jsonObject) {
        return jsonObject.get("result");
    }

    @Nullable
    public static JsonObject getError(JsonObject jsonObject) {
        return GsonHelper.getAsJsonObject(jsonObject, "error", null);
    }
}

