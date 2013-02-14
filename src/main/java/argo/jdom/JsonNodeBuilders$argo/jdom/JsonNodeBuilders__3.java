package argo.jdom.JsonNodeBuilders$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.JsonNodeBuilder;
import argo.jdom.JsonNodeFactories;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeBuilders__3 implements JsonNodeBuilder<JsonNode> {
    @Override
    public JsonNode build() {
        return JsonNodeFactories.falseNode();
    }
}

