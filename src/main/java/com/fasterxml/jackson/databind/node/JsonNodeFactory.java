package com.fasterxml.jackson.databind.node;

import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonNodeFactory {
    public static final JsonNodeFactory instance = new JsonNodeFactory();

    protected JsonNodeFactory() {
    }

    public BooleanNode booleanNode(boolean var1) {
        return var1 ? BooleanNode.getTrue() : BooleanNode.getFalse();
    }

    public NullNode nullNode() {
        return NullNode.getInstance();
    }

    public NumericNode numberNode(byte var1) {
        return IntNode.valueOf(var1);
    }

    public ValueNode numberNode(Byte var1) {
        return var1 == null ? this.nullNode() : IntNode.valueOf(var1.intValue());
    }

    public NumericNode numberNode(short var1) {
        return IntNode.valueOf(var1);
    }

    public ValueNode numberNode(Short var1) {
        return var1 == null ? this.nullNode() : IntNode.valueOf(var1);
    }

    public NumericNode numberNode(int var1) {
        return IntNode.valueOf(var1);
    }

    public ValueNode numberNode(Integer var1) {
        return var1 == null ? this.nullNode() : IntNode.valueOf(var1);
    }

    public NumericNode numberNode(long var1) {
        return LongNode.valueOf(var1);
    }

    public ValueNode numberNode(Long var1) {
        return var1 == null ? this.nullNode() : LongNode.valueOf(var1);
    }

    public NumericNode numberNode(BigInteger var1) {
        return BigIntegerNode.valueOf(var1);
    }

    public NumericNode numberNode(float var1) {
        return DoubleNode.valueOf(var1);
    }

    public ValueNode numberNode(Float var1) {
        return var1 == null ? this.nullNode() : DoubleNode.valueOf(var1.doubleValue());
    }

    public NumericNode numberNode(double var1) {
        return DoubleNode.valueOf(var1);
    }

    public ValueNode numberNode(Double var1) {
        return var1 == null ? this.nullNode() : DoubleNode.valueOf(var1);
    }

    public NumericNode numberNode(BigDecimal var1) {
        return DecimalNode.valueOf(var1);
    }

    public TextNode textNode(String var1) {
        return TextNode.valueOf(var1);
    }

    public BinaryNode binaryNode(byte[] var1) {
        return BinaryNode.valueOf(var1);
    }

    public BinaryNode binaryNode(byte[] var1, int var2, int var3) {
        return BinaryNode.valueOf(var1, var2, var3);
    }

    public ArrayNode arrayNode() {
        return new ArrayNode(this);
    }

    public ObjectNode objectNode() {
        return new ObjectNode(this);
    }

    public POJONode POJONode(Object var1) {
        return new POJONode(var1);
    }
}

