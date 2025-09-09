package net.minecraft.server.dedicated.management;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;

public enum ManagementError {
    PARSE_ERROR(-32700, "Parse error"),
    INVALID_REQUEST(-32600, "Invalid Request"),
    METHOD_NOT_FOUND(-32601, "Method not found"),
    INVALID_PARAMS(-32602, "Invalid params"),
    INTERNAL_ERROR(-32603, "Internal error");

    private final int code;
    private final String message;

    ManagementError(final int code, final String message) {
        this.code = code;
        this.message = message;
    }

    public JsonObject encode(@Nullable JsonElement json) {
        return this.encode(json, null);
    }

    public JsonObject encode(@Nullable JsonElement json, @Nullable String data) {
        return JsonRpc.encodeError(json, this.message, this.code, data);
    }

    public JsonObject encode(@Nullable String message) {
        return this.encode(null, message);
    }
}

