package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BinaryNode extends ValueNode {
    static final BinaryNode EMPTY_BINARY_NODE = new BinaryNode(new byte[0]);
    final byte[] _data;

    public BinaryNode(byte[] var1) {
        this._data = var1;
    }

    public BinaryNode(byte[] var1, int var2, int var3) {
        if (var2 == 0 && var3 == var1.length) {
            this._data = var1;
        } else {
            this._data = new byte[var3];
            System.arraycopy(var1, var2, this._data, 0, var3);
        }
    }

    public static BinaryNode valueOf(byte[] var0) {
        if (var0 == null) {
            return null;
        } else {
            return var0.length == 0 ? EMPTY_BINARY_NODE : new BinaryNode(var0);
        }
    }

    public static BinaryNode valueOf(byte[] var0, int var1, int var2) {
        if (var0 == null) {
            return null;
        } else {
            return var2 == 0 ? EMPTY_BINARY_NODE : new BinaryNode(var0, var1, var2);
        }
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.VALUE_EMBEDDED_OBJECT;
    }

    @Override
    public boolean isBinary() {
        return true;
    }

    @Override
    public byte[] binaryValue() {
        return this._data;
    }

    @Override
    public String asText() {
        return Base64Variants.getDefaultVariant().encode(this._data, false);
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeBinary(this._data);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        } else if (var1 == null) {
            return false;
        } else {
            return var1.getClass() != this.getClass() ? false : Arrays.equals(((BinaryNode)var1)._data, this._data);
        }
    }

    @Override
    public int hashCode() {
        return this._data == null ? -1 : this._data.length;
    }

    @Override
    public String toString() {
        return Base64Variants.getDefaultVariant().encode(this._data, true);
    }
}

