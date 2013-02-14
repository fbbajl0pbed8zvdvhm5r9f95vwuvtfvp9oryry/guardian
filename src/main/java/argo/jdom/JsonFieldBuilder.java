package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonFieldBuilder {
    private JsonNodeBuilder<JsonStringNode> keyBuilder;
    private JsonNodeBuilder valueBuilder;

    private JsonFieldBuilder() {
    }

    static JsonFieldBuilder aJsonFieldBuilder() {
        return new JsonFieldBuilder();
    }

    JsonFieldBuilder withKey(JsonNodeBuilder<JsonStringNode> var1) {
        this.keyBuilder = var1;
        return this;
    }

    JsonFieldBuilder withValue(JsonNodeBuilder var1) {
        this.valueBuilder = var1;
        return this;
    }

    JsonStringNode buildKey() {
        return this.keyBuilder.build();
    }

    JsonNode buildValue() {
        return this.valueBuilder.build();
    }
}

