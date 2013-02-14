package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ContainerNode<T extends ContainerNode<T>> extends BaseJsonNode {
    protected final JsonNodeFactory _nodeFactory;

    protected ContainerNode(JsonNodeFactory var1) {
        this._nodeFactory = var1;
    }

    @Override
    public boolean isContainerNode() {
        return true;
    }

    @Override
    public abstract JsonToken asToken();

    @Override
    public String asText() {
        return "";
    }

    @Override
    public abstract JsonNode findValue(String string);

    @Override
    public abstract ObjectNode findParent(String string);

    @Override
    public abstract List<JsonNode> findValues(String string, List<JsonNode> list);

    @Override
    public abstract List<JsonNode> findParents(String string, List<JsonNode> list);

    @Override
    public abstract List<String> findValuesAsText(String string, List<String> list);

    @Override
    public abstract int size();

    @Override
    public abstract JsonNode get(int i);

    @Override
    public abstract JsonNode get(String string);

    public final ArrayNode arrayNode() {
        return this._nodeFactory.arrayNode();
    }

    public final ObjectNode objectNode() {
        return this._nodeFactory.objectNode();
    }

    public final NullNode nullNode() {
        return this._nodeFactory.nullNode();
    }

    public final BooleanNode booleanNode(boolean var1) {
        return this._nodeFactory.booleanNode(var1);
    }

    public final NumericNode numberNode(byte var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(short var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(int var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(long var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(float var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(double var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final NumericNode numberNode(BigDecimal var1) {
        return this._nodeFactory.numberNode(var1);
    }

    public final TextNode textNode(String var1) {
        return this._nodeFactory.textNode(var1);
    }

    public final BinaryNode binaryNode(byte[] var1) {
        return this._nodeFactory.binaryNode(var1);
    }

    public final BinaryNode binaryNode(byte[] var1, int var2, int var3) {
        return this._nodeFactory.binaryNode(var1, var2, var3);
    }

    public final POJONode POJONode(Object var1) {
        return this._nodeFactory.POJONode(var1);
    }

    public abstract T removeAll();
}

