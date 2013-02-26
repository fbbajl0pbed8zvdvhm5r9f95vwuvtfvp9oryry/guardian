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

    public abstract Map getFields();

    public abstract List getElements();

    public final Boolean getBooleanValue(Object... var1) {
        return (Boolean)this.wrapExceptionsFor(JsonNodeSelectors.aBooleanNode(var1), this, var1);
    }

    public final String getStringValue(Object... var1) {
        return (String)this.wrapExceptionsFor(JsonNodeSelectors.aStringNode(var1), this, var1);
    }

    public final String getNumberValue(Object... var1) {
        return (String)this.wrapExceptionsFor(JsonNodeSelectors.aNullableNumber(var1), this, var1);
    }

    public final boolean isArrayNode(Object... var1) {
        return JsonNodeSelectors.anArrayNode(var1).matches(this);
    }

    public final List getArrayNode(Object... var1) {
        return (List)this.wrapExceptionsFor(JsonNodeSelectors.anArrayNode(var1), this, var1);
    }

    private Object wrapExceptionsFor(JsonNodeSelector var1, JsonNode var2, Object[] var3) {
        try {
            return var1.getValue(var2);
        } catch (JsonNodeDoesNotMatchChainedJsonNodeSelectorException var5) {
            throw JsonNodeDoesNotMatchPathElementsException.jsonNodeDoesNotMatchPathElementsException(var5, var3, JsonNodeFactories.array(var2));
        }
    }
}

