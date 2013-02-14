package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonStringNodeBuilder implements JsonNodeBuilder<JsonStringNode> {
    private final String value;

    JsonStringNodeBuilder(String var1) {
        this.value = var1;
    }

    public JsonStringNode build() {
        return JsonNodeFactories.string(this.value);
    }
}

