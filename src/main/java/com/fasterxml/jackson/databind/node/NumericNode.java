package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonParser$NumberType;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class NumericNode extends ValueNode {
    protected NumericNode() {
    }

    @Override
    public final boolean isNumber() {
        return true;
    }

    @Override
    public abstract JsonParser$NumberType numberType();

    @Override
    public abstract Number numberValue();

    @Override
    public abstract int intValue();

    @Override
    public abstract long longValue();

    @Override
    public abstract double doubleValue();

    @Override
    public abstract BigDecimal decimalValue();

    @Override
    public abstract BigInteger bigIntegerValue();

    @Override
    public abstract boolean canConvertToInt();

    @Override
    public abstract boolean canConvertToLong();

    @Override
    public abstract String asText();

    @Override
    public int asInt() {
        return this.intValue();
    }

    @Override
    public int asInt(int var1) {
        return this.intValue();
    }

    @Override
    public long asLong() {
        return this.longValue();
    }

    @Override
    public long asLong(long var1) {
        return this.longValue();
    }

    @Override
    public double asDouble() {
        return this.doubleValue();
    }

    @Override
    public double asDouble(double var1) {
        return this.doubleValue();
    }
}

