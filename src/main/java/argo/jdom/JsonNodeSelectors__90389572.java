package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__90389572 extends LeafFunctor {
    public boolean matchesNode(JsonNode var1) {
        return JsonNodeType.NUMBER == var1.getType();
    }

    @Override
    public String shortForm() {
        return "A short form nullable number";
    }

    public String typeSafeApplyTo(JsonNode var1) {
        return var1.getText();
    }

    @Override
    public String toString() {
        return "a value that is a number";
    }
}

