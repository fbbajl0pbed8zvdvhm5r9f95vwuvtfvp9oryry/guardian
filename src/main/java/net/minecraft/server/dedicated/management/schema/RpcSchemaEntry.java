package net.minecraft.server.dedicated.management.schema;

public record RpcSchemaEntry(String reference, RpcSchema schema) {
    public RpcSchema ref() {
        return RpcSchema.ofReference(this.reference);
    }

    public RpcSchema array() {
        return RpcSchema.ofArray(RpcItemSchema.ofReference(this.reference));
    }
}

