package net.minecraft.server.dedicated.management.schema;

import java.net.URI;

public record RpcSchemaEntry(String name, URI reference, RpcSchema schema) {
    public RpcSchema ref() {
        return RpcSchema.ofReference(this.reference);
    }

    public RpcSchema array() {
        return RpcSchema.ofArray(RpcItemSchema.ofReference(this.reference));
    }
}

