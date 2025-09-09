package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;

public enum JsonRPCErrors {
    PARSE_ERROR(-32700, "Parse error"),
    INVALID_REQUEST(-32600, "Invalid Request"),
    METHOD_NOT_FOUND(-32601, "Method not found"),
    INVALID_PARAMS(-32602, "Invalid params"),
    INTERNAL_ERROR(-32603, "Internal error");

    private final int errorCode;
    private final String message;

    JsonRPCErrors(final int i, final String string) {
        this.errorCode = i;
        this.message = string;
    }

    public JsonObject create(@Nullable JsonElement jsonElement) {
        return this.create(jsonElement, null);
    }

    public JsonObject create(@Nullable JsonElement jsonElement, @Nullable String string) {
        return JsonRPCUtils.createError(jsonElement, this.message, this.errorCode, string);
    }

    public JsonObject createWithMessage(@Nullable String string) {
        return this.create(null, string);
    }
}

