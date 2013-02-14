package argo.jdom.JsonNodeSelectors$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.JsonNodeType;
import argo.jdom.LeafFunctor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__1 extends LeafFunctor<JsonNode, String> {
    public boolean matchesNode(JsonNode var1) {
        return JsonNodeType.STRING == var1.getType();
    }

    @Override
    public String shortForm() {
        return "A short form string";
    }

    public String typeSafeApplyTo(JsonNode var1) {
        return var1.getText();
    }

    @Override
    public String toString() {
        return "a value that is a string";
    }
}

