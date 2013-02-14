package argo.jdom;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonNode {
    JsonNode() {
    }

    public abstract JsonNodeType getType();

    public abstract String getText();

    public abstract Map<JsonStringNode, JsonNode> getFields();

    public abstract List<JsonNode> getElements();

    public final String getStringValue(Object... var1) {
        return this.wrapExceptionsFor(JsonNodeSelectors.aStringNode(var1), this, var1);
    }

    public final List<JsonNode> getArrayNode(Object... var1) {
        return this.wrapExceptionsFor(JsonNodeSelectors.anArrayNode(var1), this, var1);
    }

    private <T, V extends JsonNode> T wrapExceptionsFor(JsonNodeSelector<V, T> var1, V var2, Object[] var3) {
        try {
            return (T)var1.getValue(var2);
        } catch (JsonNodeDoesNotMatchChainedJsonNodeSelectorException var5) {
            throw JsonNodeDoesNotMatchPathElementsException.jsonNodeDoesNotMatchPathElementsException(var5, var3, JsonNodeFactories.array(var2));
        }
    }
}

