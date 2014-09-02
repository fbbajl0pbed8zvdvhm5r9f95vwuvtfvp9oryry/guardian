package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2394;
import net.minecraft.class_2524;
import net.minecraft.class_2525;
import net.minecraft.class_4988;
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
    private int field_22405;
    private boolean textured;
    private int drawMode;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int field_22370;
    private int field_22406;
    private VertexFormat format;
    private boolean building;
    private int field_22407;

    public BufferBuilder(int var1) {
        this.field_22407 = var1;
        this.buffer = GlAllocationUtils.allocateByteBuffer(var1 * 4);
        this.intBuffer = this.buffer.asIntBuffer();
        this.floatBuffer = this.buffer.asFloatBuffer();
        this.format = new VertexFormat();
        this.format.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3));
    }

    private void grow(int var1) {
        LogManager.getLogger()
            .warn("Needed to grow BufferBuilder buffer: Old size " + this.field_22407 * 4 + " bytes, new size " + (this.field_22407 * 4 + var1) + " bytes.");
        this.field_22407 += var1 / 4;
        ByteBuffer var2 = GlAllocationUtils.allocateByteBuffer(this.field_22407 * 4);
        ((Buffer)this.intBuffer).position(0);
        var2.asIntBuffer().put(this.intBuffer);
        this.buffer = var2;
        this.intBuffer = this.buffer.asIntBuffer();
        this.floatBuffer = this.buffer.asFloatBuffer();
    }

    public class_2394 method_9730(float var1, float var2, float var3) {
        int[] var4 = new int[this.field_22405];
        PriorityQueue var5 = new PriorityQueue(
            this.field_22405,
            new class_4988(
                this.floatBuffer, (float)(var1 + this.offsetX), (float)(var2 + this.offsetY), (float)(var3 + this.offsetZ), this.format.getVertexSize() / 4
            )
        );
        int var6 = this.format.getVertexSize();

        for (int var7 = 0; var7 < this.field_22405; var7 += var6) {
            var5.add(var7);
        }

        for (int var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
                var4[var10 + var9] = this.intBuffer.get(var8 + var9);
            }
        }

        ((Buffer)this.intBuffer).clear();
        this.intBuffer.put(var4);
        return new class_2394(this, var4, this.field_22405, this.vertexCount, new VertexFormat(this.format));
    }

    public void method_9738(class_2394 var1) {
        ((Buffer)this.intBuffer).clear();
        this.intBuffer.put(var1.method_9760());
        this.field_22405 = var1.method_21825();
        this.vertexCount = var1.method_9761();
        this.format = new VertexFormat(var1.method_9762());
    }

    public void reset() {
        this.vertexCount = 0;
        this.field_22405 = 0;
        this.format.method_21815();
        this.format.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3));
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
        if (!this.format.method_21816(0) && !this.format.method_21816(1)) {
            VertexFormatElement var5 = new VertexFormatElement(0, class_2524.FLOAT, class_2525.UV, 2);
            this.format.method_10334(var5);
        }

        this.field_22366 = var1;
        this.field_22367 = var3;
    }

    public void method_21804(int var1) {
        if (!this.format.method_21816(1)) {
            if (!this.format.method_21816(0)) {
                this.format.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.UV, 2));
            }

            VertexFormatElement var2 = new VertexFormatElement(1, class_2524.SHORT, class_2525.UV, 2);
            this.format.method_10334(var2);
        }

        this.field_22368 = var1;
    }

    public void method_21803(float var1, float var2, float var3) {
        this.method_21801((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F));
    }

    public void method_9731(float var1, float var2, float var3, float var4) {
        this.method_21805((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
    }

    public void method_21801(int var1, int var2, int var3) {
        this.method_21805(var1, var2, var3, 255);
    }

    public void faceTexture2(int var1, int var2, int var3, int var4) {
        int var5 = (this.vertexCount - 4) * (this.format.getVertexSize() / 4) + this.format.getUvIndex(1) / 4;
        int var6 = this.format.getVertexSize() >> 2;
        this.intBuffer.put(var5, var1);
        this.intBuffer.put(var5 + var6, var2);
        this.intBuffer.put(var5 + var6 * 2, var3);
        this.intBuffer.put(var5 + var6 * 3, var4);
    }

    public void postProcessFacePosition(double var1, double var3, double var5) {
        if (this.field_22405 >= this.field_22407 - this.format.getVertexSize()) {
            this.grow(2097152);
        }

        int var7 = this.format.getVertexSize() / 4;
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
        int var6 = this.intBuffer.get(var5);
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

        if (this.textured) {
            var6 = -1;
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

    public void method_21805(int var1, int var2, int var3, int var4) {
        if (!this.textured) {
            if (var1 > 255) {
                var1 = 255;
            }

            if (var2 > 255) {
                var2 = 255;
            }

            if (var3 > 255) {
                var3 = 255;
            }

            if (var4 > 255) {
                var4 = 255;
            }

            if (var1 < 0) {
                var1 = 0;
            }

            if (var2 < 0) {
                var2 = 0;
            }

            if (var3 < 0) {
                var3 = 0;
            }

            if (var4 < 0) {
                var4 = 0;
            }

            if (!this.format.method_21818()) {
                VertexFormatElement var5 = new VertexFormatElement(0, class_2524.UBYTE, class_2525.COLOR, 4);
                this.format.method_10334(var5);
            }

            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.field_22369 = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.field_22369 = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void method_21824(byte var1, byte var2, byte var3) {
        this.method_21801(var1 & 255, var2 & 255, var3 & 255);
    }

    public void method_9728(double var1, double var3, double var5, double var7, double var9) {
        this.method_21799(var7, var9);
        this.method_9742(var1, var3, var5);
    }

    public void method_21802(VertexFormat var1) {
        this.format = new VertexFormat(var1);
    }

    public void putArray(int[] var1) {
        int var2 = this.format.getVertexSize() / 4;
        this.vertexCount += var1.length / var2;
        ((Buffer)this.intBuffer).position(this.field_22405);
        this.intBuffer.put(var1);
        this.field_22405 += var1.length;
    }

    public void method_9742(double var1, double var3, double var5) {
        if (this.field_22405 >= this.field_22407 - this.format.getVertexSize()) {
            this.grow(2097152);
        }

        for (VertexFormatElement var9 : this.format.getElements()) {
            int var10 = var9.method_21828() >> 2;
            int var11 = this.field_22405 + var10;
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

        this.field_22405 = this.field_22405 + (this.format.getVertexSize() >> 2);
        this.vertexCount++;
    }

    public void method_21807(int var1) {
        int var2 = var1 >> 16 & 0xFF;
        int var3 = var1 >> 8 & 0xFF;
        int var4 = var1 & 0xFF;
        this.method_21801(var2, var3, var4);
    }

    public void method_21800(int var1, int var2) {
        int var3 = var1 >> 16 & 0xFF;
        int var4 = var1 >> 8 & 0xFF;
        int var5 = var1 & 0xFF;
        this.method_21805(var3, var4, var5, var2);
    }

    public void enableTexture() {
        this.textured = true;
    }

    public void method_21808(float var1, float var2, float var3) {
        if (!this.format.method_21817()) {
            VertexFormatElement var4 = new VertexFormatElement(0, class_2524.BYTE, class_2525.NORMAL, 3);
            this.format.method_10334(var4);
            this.format.method_10334(new VertexFormatElement(0, class_2524.UBYTE, class_2525.PADDING, 1));
        }

        byte var7 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        this.field_22370 = var7 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
    }

    public void putNormal(float var1, float var2, float var3) {
        byte var4 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        int var7 = this.format.getVertexSize() >> 2;
        int var8 = (this.vertexCount - 4) * var7 + this.format.getNormalIndex() / 4;
        this.field_22370 = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
        this.intBuffer.put(var8, this.field_22370);
        this.intBuffer.put(var8 + var7, this.field_22370);
        this.intBuffer.put(var8 + var7 * 2, this.field_22370);
        this.intBuffer.put(var8 + var7 * 3, this.field_22370);
    }

    public void offset(double var1, double var3, double var5) {
        this.offsetX = var1;
        this.offsetY = var3;
        this.offsetZ = var5;
    }

    public int method_9752() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        this.building = false;
        if (this.vertexCount > 0) {
            ((Buffer)this.buffer).position(0);
            ((Buffer)this.buffer).limit(this.field_22405 * 4);
        }

        this.field_22406 = this.field_22405 * 4;
        return this.field_22406;
    }

    public int method_9757() {
        return this.field_22406;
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

