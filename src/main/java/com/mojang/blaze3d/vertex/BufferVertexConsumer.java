package com.mojang.blaze3d.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public interface BufferVertexConsumer extends VertexConsumer {
    VertexFormatElement currentElement();

    void nextElement();

    void putByte(int index, byte byteValue);

    void putShort(int index, short shortValue);

    void putFloat(int index, float floatValue);

    @Override
    default VertexConsumer vertex(double x, double y, double z) {
        if (this.currentElement().getType() != VertexFormatElement.Type.FLOAT) {
            throw new IllegalStateException();
        }

        this.putFloat(0, (float)x);
        this.putFloat(4, (float)y);
        this.putFloat(8, (float)z);
        this.nextElement();
        return this;
    }

    @Override
    default VertexConsumer color(int red, int green, int blue, int alpha) {
        VertexFormatElement vertexFormatElement = this.currentElement();
        if (vertexFormatElement.getUsage() != VertexFormatElement.Usage.COLOR) {
            return this;
        }

        if (vertexFormatElement.getType() != VertexFormatElement.Type.UBYTE) {
            throw new IllegalStateException();
        }

        this.putByte(0, (byte)red);
        this.putByte(1, (byte)green);
        this.putByte(2, (byte)blue);
        this.putByte(3, (byte)alpha);
        this.nextElement();
        return this;
    }

    @Override
    default VertexConsumer uv(float u, float v) {
        VertexFormatElement vertexFormatElement = this.currentElement();
        if (vertexFormatElement.getUsage() == VertexFormatElement.Usage.UV && vertexFormatElement.getIndex() == 0) {
            if (vertexFormatElement.getType() != VertexFormatElement.Type.FLOAT) {
                throw new IllegalStateException();
            }

            this.putFloat(0, u);
            this.putFloat(4, v);
            this.nextElement();
            return this;
        } else {
            return this;
        }
    }

    @Override
    default VertexConsumer overlayCoords(int u, int v) {
        return this.uvShort((short)u, (short)v, 1);
    }

    @Override
    default VertexConsumer uv2(int u, int v) {
        return this.uvShort((short)u, (short)v, 2);
    }

    default VertexConsumer uvShort(short u, short v, int index) {
        VertexFormatElement vertexFormatElement = this.currentElement();
        if (vertexFormatElement.getUsage() != VertexFormatElement.Usage.UV || vertexFormatElement.getIndex() != index) {
            return this;
        }

        if (vertexFormatElement.getType() != VertexFormatElement.Type.SHORT) {
            throw new IllegalStateException();
        }

        this.putShort(0, u);
        this.putShort(2, v);
        this.nextElement();
        return this;
    }

    @Override
    default VertexConsumer normal(float x, float y, float z) {
        VertexFormatElement vertexFormatElement = this.currentElement();
        if (vertexFormatElement.getUsage() != VertexFormatElement.Usage.NORMAL) {
            return this;
        }

        if (vertexFormatElement.getType() != VertexFormatElement.Type.BYTE) {
            throw new IllegalStateException();
        }

        this.putByte(0, normalIntValue(x));
        this.putByte(1, normalIntValue(y));
        this.putByte(2, normalIntValue(z));
        this.nextElement();
        return this;
    }

    static byte normalIntValue(float num) {
        return (byte)((int)(Mth.clamp(num, -1.0F, 1.0F) * 127.0F) & 0xFF);
    }
}

