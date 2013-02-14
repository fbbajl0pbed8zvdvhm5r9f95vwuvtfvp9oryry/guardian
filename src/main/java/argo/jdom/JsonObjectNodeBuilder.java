package argo.jdom;

import argo.jdom.JsonObjectNodeBuilder$argo.jdom.JsonObjectNodeBuilder__1;
import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonObjectNodeBuilder implements JsonNodeBuilder<JsonRootNode> {
    private final List<JsonFieldBuilder> fieldBuilders = new LinkedList<>();

    JsonObjectNodeBuilder() {
    }

    public JsonObjectNodeBuilder withField(JsonFieldBuilder var1) {
        this.fieldBuilders.add(var1);
        return this;
    }

    public JsonRootNode build() {
        return JsonNodeFactories.object(new JsonObjectNodeBuilder__1(this));
    }
}

