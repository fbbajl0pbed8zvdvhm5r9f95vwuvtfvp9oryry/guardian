package net.minecraft.server.dedicated.management;

import com.google.gson.JsonObject;

public class RpcRemoteErrorException extends RuntimeException {
    private final Integer id;
    private final JsonObject error;

    public RpcRemoteErrorException(Integer id, JsonObject error) {
        this.id = id;
        this.error = error;
    }

    private JsonObject getError() {
        return this.error;
    }

    private Integer getId() {
        return this.id;
    }
}

