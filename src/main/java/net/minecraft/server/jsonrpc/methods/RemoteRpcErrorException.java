package net.minecraft.server.jsonrpc.methods;

import com.google.gson.JsonObject;

public class RemoteRpcErrorException extends RuntimeException {
    private final Integer id;
    private final JsonObject error;

    public RemoteRpcErrorException(Integer integer, JsonObject jsonObject) {
        this.id = integer;
        this.error = jsonObject;
    }

    private JsonObject getError() {
        return this.error;
    }

    private Integer getId() {
        return this.id;
    }
}

