package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2394;
import net.minecraft.class_4775;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;

@Environment(EnvType.CLIENT)
public class BufferBuilder {
    private ByteBuffer buffer;
    private IntBuffer intBuffer;
    private FloatBuffer floatBuffer;
    private int vertexCount;
    private double field_22366;
    private double field_22367;
    private int field_22368;
    private int field_22369;
    private boolean textured;
    private int drawMode;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int field_22370;
    private VertexFormat format;
    private boolean building;

    public BufferBuilder(int var1) {
        this.buffer = GlAllocationUtils.allocateByteBuffer(var1 * 4);
        this.intBuffer = this.buffer.asIntBuffer();
        this.floatBuffer = this.buffer.asFloatBuffer();
        this.format = new VertexFormat();
        this.format.method_10334(VertexFormats.POSITION_ELEMENT);
    }

    private void grow(int var1) {
        if (var1 > this.intBuffer.remaining()) {
            int var2 = this.buffer.capacity();
            int var3 = var2 % 2097152;
            int var4 = var3 + (((this.intBuffer.position() + var1) * 4 - var3) / 2097152 + 1) * 2097152;
            LogManager.getLogger().warn("Needed to grow BufferBuilder buffer: Old size " + var2 + " bytes, new size " + var4 + " bytes.");
            int var5 = this.intBuffer.position();
            ByteBuffer var6 = GlAllocationUtils.allocateByteBuffer(var4);
            ((Buffer)this.buffer).position(0);
            var6.put(this.buffer);
            ((Buffer)var6).rewind();
            this.buffer = var6;
            this.floatBuffer = this.buffer.asFloatBuffer().asReadOnlyBuffer();
            this.intBuffer = this.buffer.asIntBuffer();
            ((Buffer)this.intBuffer).position(var5);
        }
    }

    public void sortQuads(float var1, float var2, float var3) {
        int var4 = this.vertexCount / 4;
        float[] var5 = new float[var4];

        for (int var6 = 0; var6 < var4; var6++) {
            var5[var6] = getDistanceSq(
                this.floatBuffer,
                (float)(var1 + this.offsetX),
                (float)(var2 + this.offsetY),
                (float)(var3 + this.offsetZ),
                this.format.getVertexSizeInteger(),
                var6 * this.format.getVertexSize()
            );
        }

        Integer[] var15 = new Integer[var4];

        for (int var7 = 0; var7 < var15.length; var7++) {
            var15[var7] = var7;
        }

        Arrays.sort(var15, new class_4775(this, var5));
        BitSet var16 = new BitSet();
        int var8 = this.format.getVertexSize();
        int[] var9 = new int[var8];

        for (int var17 = 0; (var17 = var16.nextClearBit(var17)) < var15.length; var17++) {
            int var11 = var15[var17];
            if (var11 != var17) {
                ((Buffer)this.intBuffer).limit(var11 * var8 + var8);
                ((Buffer)this.intBuffer).position(var11 * var8);
                this.intBuffer.get(var9);
                int var12 = var11;

                for (int var13 = var15[var12]; var12 != var17; var13 = var15[var12]) {
                    ((Buffer)this.intBuffer).limit(var13 * var8 + var8);
                    ((Buffer)this.intBuffer).position(var13 * var8);
                    IntBuffer var14 = this.intBuffer.slice();
                    ((Buffer)this.intBuffer).limit(var12 * var8 + var8);
                    ((Buffer)this.intBuffer).position(var12 * var8);
                    this.intBuffer.put(var14);
                    var16.set(var12);
                    var12 = var13;
                }

                ((Buffer)this.intBuffer).limit(var17 * var8 + var8);
                ((Buffer)this.intBuffer).position(var17 * var8);
                this.intBuffer.put(var9);
            }

            var16.set(var17);
        }
    }

    public class_2394 method_9727() {
        ((Buffer)this.intBuffer).rewind();
        int var1 = this.method_9757();
        ((Buffer)this.intBuffer).limit(var1);
        int[] var2 = new int[var1];
        this.intBuffer.get(var2);
        ((Buffer)this.intBuffer).limit(this.intBuffer.capacity());
        ((Buffer)this.intBuffer).position(var1);
        return new class_2394(this, var2, new VertexFormat(this.format));
    }

    private int method_9757() {
        return this.vertexCount * this.format.getVertexSizeInteger();
    }

    private static float getDistanceSq(FloatBuffer var0, float var1, float var2, float var3, int var4, int var5) {
        float var6 = var0.get(var5 + var4 * 0 + 0);
        float var7 = var0.get(var5 + var4 * 0 + 1);
        float var8 = var0.get(var5 + var4 * 0 + 2);
        float var9 = var0.get(var5 + var4 * 1 + 0);
        float var10 = var0.get(var5 + var4 * 1 + 1);
        float var11 = var0.get(var5 + var4 * 1 + 2);
        float var12 = var0.get(var5 + var4 * 2 + 0);
        float var13 = var0.get(var5 + var4 * 2 + 1);
        float var14 = var0.get(var5 + var4 * 2 + 2);
        float var15 = var0.get(var5 + var4 * 3 + 0);
        float var16 = var0.get(var5 + var4 * 3 + 1);
        float var17 = var0.get(var5 + var4 * 3 + 2);
        float var18 = (var6 + var9 + var12 + var15) * 0.25F - var1;
        float var19 = (var7 + var10 + var13 + var16) * 0.25F - var2;
        float var20 = (var8 + var11 + var14 + var17) * 0.25F - var3;
        return var18 * var18 + var19 * var19 + var20 * var20;
    }

    public void method_9738(class_2394 var1) {
        ((Buffer)this.intBuffer).clear();
        this.grow(var1.method_9760().length);
        this.intBuffer.put(var1.method_9760());
        this.vertexCount = var1.method_9761();
        this.format = new VertexFormat(var1.method_9762());
    }

    public void reset() {
        this.vertexCount = 0;
        this.format.method_21815();
        this.format.method_10334(VertexFormats.POSITION_ELEMENT);
    }

    public void method_21806() {
        this.method_9737(7);
    }

    public void method_9737(int var1) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.building = true;
        this.reset();
        this.drawMode = var1;
        this.textured = false;
    }

    public void method_21799(double var1, double var3) {
        if (!this.format.method_21816(0)) {
            this.format.method_10334(VertexFormats.TEXTURE_FLOAT_ELEMENT);
        }

        this.field_22366 = var1;
        this.field_22367 = var3;
    }

    public void method_21804(int var1) {
        if (!this.format.method_21816(1)) {
            if (!this.format.method_21816(0)) {
                this.format.method_10334(VertexFormats.TEXTURE_FLOAT_ELEMENT);
            }

            this.format.method_10334(VertexFormats.TEXTURE_SHORT_ELEMENT);
        }

        this.field_22368 = var1;
    }

    public void faceTexture2(int var1, int var2, int var3, int var4) {
        int var5 = (this.vertexCount - 4) * this.format.getVertexSizeInteger() + this.format.getUvIndex(1) / 4;
        int var6 = this.format.getVertexSize() >> 2;
        this.intBuffer.put(var5, var1);
        this.intBuffer.put(var5 + var6, var2);
        this.intBuffer.put(var5 + var6 * 2, var3);
        this.intBuffer.put(var5 + var6 * 3, var4);
    }

    public void postProcessFacePosition(double var1, double var3, double var5) {
        int var7 = this.format.getVertexSizeInteger();
        int var8 = (this.vertexCount - 4) * var7;

        for (int var9 = 0; var9 < 4; var9++) {
            int var10 = var8 + var9 * var7;
            int var11 = var10 + 1;
            int var12 = var11 + 1;
            this.intBuffer.put(var10, Float.floatToRawIntBits((float)(var1 + this.offsetX) + Float.intBitsToFloat(this.intBuffer.get(var10))));
            this.intBuffer.put(var11, Float.floatToRawIntBits((float)(var3 + this.offsetY) + Float.intBitsToFloat(this.intBuffer.get(var11))));
            this.intBuffer.put(var12, Float.floatToRawIntBits((float)(var5 + this.offsetZ) + Float.intBitsToFloat(this.intBuffer.get(var12))));
        }
    }

    private int method_1308(int var1) {
        return ((this.vertexCount - var1) * this.format.getVertexSize() + this.format.getColorIndex()) / 4;
    }

    public void faceTint(float var1, float var2, float var3, int var4) {
        int var5 = this.method_1308(var4);
        int var6 = -1;
        if (!this.textured) {
            var6 = this.intBuffer.get(var5);
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                int var7 = (int)((var6 & 0xFF) * var1);
                int var8 = (int)((var6 >> 8 & 0xFF) * var2);
                int var9 = (int)((var6 >> 16 & 0xFF) * var3);
                var6 &= -16777216;
                var6 |= var9 << 16 | var8 << 8 | var7;
            } else {
                int var13 = (int)((this.field_22369 >> 24 & 0xFF) * var1);
                int var14 = (int)((this.field_22369 >> 16 & 0xFF) * var2);
                int var15 = (int)((this.field_22369 >> 8 & 0xFF) * var3);
                var6 &= 255;
                var6 |= var13 << 24 | var14 << 16 | var15 << 8;
            }
        }

        this.intBuffer.put(var5, var6);
    }

    private void putColor(int var1, int var2) {
        int var3 = this.method_1308(var2);
        int var4 = var1 >> 16 & 0xFF;
        int var5 = var1 >> 8 & 0xFF;
        int var6 = var1 & 0xFF;
        int var7 = var1 >> 24 & 0xFF;
        this.putColor(var3, var4, var5, var6, var7);
    }

    public void putColor(float var1, float var2, float var3, int var4) {
        int var5 = this.method_1308(var4);
        int var6 = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        int var7 = MathHelper.clamp((int)(var2 * 255.0F), 0, 255);
        int var8 = MathHelper.clamp((int)(var3 * 255.0F), 0, 255);
        this.putColor(var5, var6, var7, var8, 255);
    }

    private void putColor(int var1, int var2, int var3, int var4, int var5) {
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.intBuffer.put(var1, var5 << 24 | var4 << 16 | var3 << 8 | var2);
        } else {
            this.intBuffer.put(var1, var2 << 24 | var3 << 16 | var4 << 8 | var5);
        }
    }

    public void enableTexture() {
        this.textured = true;
    }

    public void method_21807(int var1) {
        this.method_21800(var1, 255);
    }

    public void method_21800(int var1, int var2) {
        int var3 = var1 >> 16 & 0xFF;
        int var4 = var1 >> 8 & 0xFF;
        int var5 = var1 & 0xFF;
        this.method_21805(var3, var4, var5, var2);
    }

    public void method_21803(float var1, float var2, float var3) {
        this.method_9731(var1, var2, var3, 1.0F);
    }

    public void method_9731(float var1, float var2, float var3, float var4) {
        this.method_21805((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
    }

    public void method_21801(int var1, int var2, int var3) {
        this.method_21805(var1, var2, var3, 255);
    }

    public void method_21805(int var1, int var2, int var3, int var4) {
        if (!this.textured) {
            var1 = MathHelper.clamp(var1, 0, 255);
            var2 = MathHelper.clamp(var2, 0, 255);
            var3 = MathHelper.clamp(var3, 0, 255);
            var4 = MathHelper.clamp(var4, 0, 255);
            if (!this.format.method_21818()) {
                this.format.method_10334(VertexFormats.COLOR_ELEMENT);
            }

            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.field_22369 = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.field_22369 = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void method_9728(double var1, double var3, double var5, double var7, double var9) {
        this.method_21799(var7, var9);
        this.method_9742(var1, var3, var5);
    }

    public void method_21802(VertexFormat var1) {
        this.format = new VertexFormat(var1);
    }

    public void putArray(int[] var1) {
        this.grow(var1.length);
        ((Buffer)this.intBuffer).position(this.method_9757());
        this.intBuffer.put(var1);
        this.vertexCount = this.vertexCount + var1.length / this.format.getVertexSizeInteger();
    }

    public void method_9742(double var1, double var3, double var5) {
        this.grow(this.format.getVertexSizeInteger());
        List var7 = this.format.getElements();

        for (int var8 = 0; var8 < var7.size(); var8++) {
            VertexFormatElement var9 = (VertexFormatElement)var7.get(var8);
            int var10 = this.format.getIndex(var8) >> 2;
            int var11 = this.method_9757() + var10;
            switch (var9.method_10349()) {
                case POSITION:
                    this.intBuffer.put(var11, Float.floatToRawIntBits((float)(var1 + this.offsetX)));
                    this.intBuffer.put(var11 + 1, Float.floatToRawIntBits((float)(var3 + this.offsetY)));
                    this.intBuffer.put(var11 + 2, Float.floatToRawIntBits((float)(var5 + this.offsetZ)));
                    break;
                case COLOR:
                    this.intBuffer.put(var11, this.field_22369);
                    break;
                case UV:
                    if (var9.getIndex() == 0) {
                        this.intBuffer.put(var11, Float.floatToRawIntBits((float)this.field_22366));
                        this.intBuffer.put(var11 + 1, Float.floatToRawIntBits((float)this.field_22367));
                    } else {
                        this.intBuffer.put(var11, this.field_22368);
                    }
                    break;
                case NORMAL:
                    this.intBuffer.put(var11, this.field_22370);
            }
        }

        this.vertexCount++;
    }

    public void method_21808(float var1, float var2, float var3) {
        if (!this.format.method_21817()) {
            this.format.method_10334(VertexFormats.NORMAL_ELEMENT);
            this.format.method_10334(VertexFormats.PADDING_ELEMENT);
        }

        this.method_21809(var1, var2, var3);
    }

    public void putNormal(float var1, float var2, float var3) {
        this.method_21809(var1, var2, var3);
        int var4 = this.format.getVertexSize() >> 2;
        int var5 = (this.vertexCount - 4) * var4 + this.format.getNormalIndex() / 4;
        this.intBuffer.put(var5, this.field_22370);
        this.intBuffer.put(var5 + var4, this.field_22370);
        this.intBuffer.put(var5 + var4 * 2, this.field_22370);
        this.intBuffer.put(var5 + var4 * 3, this.field_22370);
    }

    private void method_21809(float var1, float var2, float var3) {
        int var4 = (byte)(var1 * 127.0F) & 255;
        int var5 = (byte)(var2 * 127.0F) & 255;
        int var6 = (byte)(var3 * 127.0F) & 255;
        this.field_22370 = var4 | var5 << 8 | var6 << 16;
    }

    public void offset(double var1, double var3, double var5) {
        this.offsetX = var1;
        this.offsetY = var3;
        this.offsetZ = var5;
    }

    public void end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        this.building = false;
        ((Buffer)this.buffer).position(0);
        ((Buffer)this.buffer).limit(this.method_9757() * 4);
    }

    public ByteBuffer getByteBuffer() {
        return this.buffer;
    }

    public VertexFormat getFormat() {
        return this.format;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public int getDrawMode() {
        return this.drawMode;
    }

    public void putQuadColor(int var1) {
        for (int var2 = 0; var2 < 4; var2++) {
            this.putColor(var1, var2 + 1);
        }
    }

    public void putQuadColor(float var1, float var2, float var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            this.putColor(var1, var2, var3, var4 + 1);
        }
    }
}

