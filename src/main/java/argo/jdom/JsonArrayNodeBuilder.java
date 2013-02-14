package argo.jdom;

import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonArrayNodeBuilder implements JsonNodeBuilder<JsonRootNode> {
    private final List<JsonNodeBuilder> elementBuilders = new LinkedList<>();

    JsonArrayNodeBuilder() {
    }

    public JsonArrayNodeBuilder withElement(JsonNodeBuilder var1) {
        this.elementBuilders.add(var1);
        return this;
    }

    public JsonRootNode build() {
        LinkedList var1 = new LinkedList();

        for (JsonNodeBuilder var3 : this.elementBuilders) {
            var1.add(var3.build());
        }

        return JsonNodeFactories.array(var1);
    }
}

