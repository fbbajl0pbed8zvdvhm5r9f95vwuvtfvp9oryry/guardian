package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNumberNodeBuilder implements JsonNodeBuilder<JsonNode> {
    private final JsonNode value;

    JsonNumberNodeBuilder(String var1) {
        this.value = JsonNodeFactories.number(var1);
    }

    @Override
    public JsonNode build() {
        return this.value;
    }
}

