package net.minecraft.server.dedicated.management;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.JsonHelper;

public class JsonRpc {
    public static final String JSON_RPC_VERSION = "2.0";
    public static final String field_62309 = "1.3.2";

    public static JsonObject encodeResult(@Nullable JsonElement id, @Nullable JsonElement result) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (id != null) {
            jsonObject.add("id", id);
        }

        if (result != null) {
            jsonObject.add("result", result);
        }

        return jsonObject;
    }

    public static JsonObject encodeRequest(@Nullable Integer id, String method, List<JsonElement> parameters) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (id != null) {
            jsonObject.addProperty("id", id);
        }

        jsonObject.addProperty("method", method);
        if (!parameters.isEmpty()) {
            JsonArray jsonArray = new JsonArray(parameters.size());

            for (JsonElement jsonElement : parameters) {
                jsonArray.add(jsonElement);
            }

            jsonObject.add("params", jsonArray);
        }

        return jsonObject;
    }

    public static JsonObject encodeError(@Nullable JsonElement id, String message, int code, @Nullable String data) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (id != null) {
            jsonObject.add("id", id);
        }

        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("code", code);
        jsonObject2.addProperty("message", message);
        if (data != null && !data.isBlank()) {
            jsonObject2.addProperty("data", data);
        }

        jsonObject.add("error", jsonObject2);
        return jsonObject;
    }

    @Nullable
    public static JsonElement getId(JsonObject request) {
        JsonElement jsonElement = request.get("id");
        return jsonElement == null || !JsonHelper.isNumber(jsonElement) && !JsonHelper.isString(jsonElement) && !jsonElement.isJsonNull() ? null : jsonElement;
    }

    @Nullable
    public static String getMethod(JsonObject request) {
        return JsonHelper.getString(request, "method", null);
    }

    @Nullable
    public static JsonElement getParameters(JsonObject request) {
        return request.get("params");
    }

    @Nullable
    public static JsonElement getResult(JsonObject response) {
        return response.get("result");
    }

    @Nullable
    public static JsonObject getError(JsonObject response) {
        return JsonHelper.getObject(response, "error", null);
    }
}

