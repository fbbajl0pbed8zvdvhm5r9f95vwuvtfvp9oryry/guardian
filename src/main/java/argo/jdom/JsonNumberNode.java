package argo.jdom;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNumberNode extends JsonNode {
    private static final Pattern PATTERN = Pattern.compile("(-?)(0|([1-9]([0-9]*)))(\\.[0-9]+)?((e|E)(\\+|-)?[0-9]+)?");
    private final String value;

    JsonNumberNode(String var1) {
        if (var1 == null) {
            throw new NullPointerException("Attempt to construct a JsonNumber with a null value.");
        }

        if (!PATTERN.matcher(var1).matches()) {
            throw new IllegalArgumentException(
                "Attempt to construct a JsonNumber with a String [" + var1 + "] that does not match the JSON number specification."
            );
        }

        this.value = var1;
    }

    @Override
    public JsonNodeType getType() {
        return JsonNodeType.NUMBER;
    }

    @Override
    public String getText() {
        return this.value;
    }

    @Override
    public Map<JsonStringNode, JsonNode> getFields() {
        throw new IllegalStateException("Attempt to get fields on a JsonNode without fields.");
    }

    @Override
    public List<JsonNode> getElements() {
        throw new IllegalStateException("Attempt to get elements on a JsonNode without elements.");
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            JsonNumberNode var2 = (JsonNumberNode)var1;
            return this.value.equals(var2.value);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.value.hashCode();
    }

    @Override
    public String toString() {
        return "JsonNumberNode value:[" + this.value + "]";
    }
}

