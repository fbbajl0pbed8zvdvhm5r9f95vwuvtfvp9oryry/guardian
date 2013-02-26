package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__47159364 extends LeafFunctor {
    public boolean matchesNode(JsonNode var1) {
        return JsonNodeType.TRUE == var1.getType() || JsonNodeType.FALSE == var1.getType();
    }

    @Override
    public String shortForm() {
        return "A short form boolean";
    }

    public Boolean typeSafeApplyTo(JsonNode var1) {
        return JsonNodeType.TRUE == var1.getType();
    }

    @Override
    public String toString() {
        return "a true or false";
    }
}

