package net.minecraft.server.jsonrpc.api;

public record SchemaComponent(String ref, Schema schema) {
    public Schema asRef() {
        return Schema.ofRef(this.ref);
    }

    public Schema asArray() {
        return Schema.arrayOf(FlatSchema.ofRef(this.ref));
    }
}

