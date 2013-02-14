package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.TreeNode;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonNode implements TreeNode, Iterable<JsonNode> {
    protected static final List<JsonNode> NO_NODES = Collections.emptyList();
    protected static final List<String> NO_STRINGS = Collections.emptyList();

    public abstract <T extends JsonNode> T deepCopy();

    public boolean isValueNode() {
        return false;
    }

    public boolean isContainerNode() {
        return false;
    }

    public boolean isMissingNode() {
        return false;
    }

    public boolean isArray() {
        return false;
    }

    public boolean isObject() {
        return false;
    }

    public boolean isPojo() {
        return false;
    }

    public boolean isNumber() {
        return false;
    }

    public boolean isIntegralNumber() {
        return false;
    }

    public boolean isFloatingPointNumber() {
        return false;
    }

    public boolean isInt() {
        return false;
    }

    public boolean isLong() {
        return false;
    }

    public boolean isDouble() {
        return false;
    }

    public boolean isBigDecimal() {
        return false;
    }

    public boolean isBigInteger() {
        return false;
    }

    public boolean isTextual() {
        return false;
    }

    public boolean isBoolean() {
        return false;
    }

    public boolean isNull() {
        return false;
    }

    public boolean isBinary() {
        return false;
    }

    @Override
    public abstract JsonToken asToken();

    @Override
    public abstract JsonParser$NumberType numberType();

    public boolean canConvertToInt() {
        return false;
    }

    public boolean canConvertToLong() {
        return false;
    }

    public String textValue() {
        return null;
    }

    public byte[] binaryValue() {
        return null;
    }

    public boolean booleanValue() {
        return false;
    }

    public Number numberValue() {
        return null;
    }

    public int intValue() {
        return 0;
    }

    public long longValue() {
        return 0L;
    }

    public double doubleValue() {
        return 0.0;
    }

    public BigDecimal decimalValue() {
        return BigDecimal.ZERO;
    }

    public BigInteger bigIntegerValue() {
        return BigInteger.ZERO;
    }

    public JsonNode get(int var1) {
        return null;
    }

    public JsonNode get(String var1) {
        return null;
    }

    public abstract String asText();

    public int asInt() {
        return this.asInt(0);
    }

    public int asInt(int var1) {
        return var1;
    }

    public long asLong() {
        return this.asLong(0L);
    }

    public long asLong(long var1) {
        return var1;
    }

    public double asDouble() {
        return this.asDouble(0.0);
    }

    public double asDouble(double var1) {
        return var1;
    }

    public boolean asBoolean() {
        return this.asBoolean(false);
    }

    public boolean asBoolean(boolean var1) {
        return var1;
    }

    public boolean has(String var1) {
        return this.get(var1) != null;
    }

    public boolean has(int var1) {
        return this.get(var1) != null;
    }

    public abstract JsonNode findValue(String string);

    public final List<JsonNode> findValues(String var1) {
        List var2 = this.findValues(var1, null);
        return var2 == null ? Collections.emptyList() : var2;
    }

    public final List<String> findValuesAsText(String var1) {
        List var2 = this.findValuesAsText(var1, null);
        return var2 == null ? Collections.emptyList() : var2;
    }

    public abstract JsonNode findPath(String string);

    public abstract JsonNode findParent(String string);

    public final List<JsonNode> findParents(String var1) {
        List var2 = this.findParents(var1, null);
        return var2 == null ? Collections.emptyList() : var2;
    }

    public abstract List<JsonNode> findValues(String string, List<JsonNode> list);

    public abstract List<String> findValuesAsText(String string, List<String> list);

    public abstract List<JsonNode> findParents(String string, List<JsonNode> list);

    public int size() {
        return 0;
    }

    @Override
    public final Iterator<JsonNode> iterator() {
        return this.elements();
    }

    public Iterator<JsonNode> elements() {
        return NO_NODES.iterator();
    }

    public Iterator<String> fieldNames() {
        return NO_STRINGS.iterator();
    }

    public Iterator<Entry<String, JsonNode>> fields() {
        List var1 = Collections.emptyList();
        return var1.iterator();
    }

    public abstract JsonNode path(String string);

    public abstract JsonNode path(int i);

    public JsonNode with(String var1) {
        throw new UnsupportedOperationException("JsonNode not of type ObjectNode (but " + this.getClass().getName() + "), can not call with() on it");
    }

    public JsonNode withArray(String var1) {
        throw new UnsupportedOperationException("JsonNode not of type ObjectNode (but " + this.getClass().getName() + "), can not call withArray() on it");
    }

    @Override
    public abstract JsonParser traverse();

    @Override
    public abstract String toString();

    @Override
    public abstract boolean equals(Object object);
}

