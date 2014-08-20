package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferElementComparator;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;

@Environment(EnvType.CLIENT)
public class BufferBuilder {
    private ByteBuffer byteBuffer;
    private IntBuffer intBuffer;
    private FloatBuffer floatBuffer;
    private int vertexCount;
    private double u;
    private double v;
    private int brightness;
    private int color;
    private int index;
    private boolean uncolored;
    private int drawMode;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int normals;
    private int limit;
    private VertexFormat format;
    private boolean building;
    private int size;

    public BufferBuilder(int var1) {
        this.size = var1;
        this.byteBuffer = MemoryTracker.createByteBuffer(var1 * 4);
        this.intBuffer = this.byteBuffer.asIntBuffer();
        this.floatBuffer = this.byteBuffer.asFloatBuffer();
        this.format = new VertexFormat();
        this.format.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3));
    }

    private void grow(int var1) {
        LogManager.getLogger()
            .warn("Needed to grow BufferBuilder buffer: Old size " + this.size * 4 + " bytes, new size " + (this.size * 4 + var1) + " bytes.");
        this.size += var1 / 4;
        ByteBuffer var2 = MemoryTracker.createByteBuffer(this.size * 4);
        ((Buffer)this.intBuffer).position(0);
        var2.asIntBuffer().put(this.intBuffer);
        this.byteBuffer = var2;
        this.intBuffer = this.byteBuffer.asIntBuffer();
        this.floatBuffer = this.byteBuffer.asFloatBuffer();
    }

    public BufferBuilder__State buildState(float var1, float var2, float var3) {
        int[] var4 = new int[this.index];
        PriorityQueue var5 = new PriorityQueue(
            this.index,
            new BufferElementComparator(
                this.floatBuffer, (float)(var1 + this.offsetX), (float)(var2 + this.offsetY), (float)(var3 + this.offsetZ), this.format.getVertexSize() / 4
            )
        );
        int var6 = this.format.getVertexSize();

        for (int var7 = 0; var7 < this.index; var7 += var6) {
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
        return new BufferBuilder__State(this, var4, this.index, this.vertexCount, new VertexFormat(this.format));
    }

    public void setState(BufferBuilder__State var1) {
        ((Buffer)this.intBuffer).clear();
        this.intBuffer.put(var1.getBuffer());
        this.index = var1.getIndex();
        this.vertexCount = var1.getVertexCount();
        this.format = new VertexFormat(var1.getFormat());
    }

    public void clear() {
        this.vertexCount = 0;
        this.index = 0;
        this.format.clear();
        this.format.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3));
    }

    public void begin() {
        this.begin(7);
    }

    public void begin(int var1) {
        if (this.building) {
            throw new IllegalStateException("Already building!");
        }

        this.building = true;
        this.clear();
        this.drawMode = var1;
        this.uncolored = false;
    }

    public void texture(double var1, double var3) {
        if (!this.format.hasUv(0) && !this.format.hasUv(1)) {
            VertexFormatElement var5 = new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.UV, 2);
            this.format.add(var5);
        }

        this.u = var1;
        this.v = var3;
    }

    public void brightness(int var1) {
        if (!this.format.hasUv(1)) {
            if (!this.format.hasUv(0)) {
                this.format.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.UV, 2));
            }

            VertexFormatElement var2 = new VertexFormatElement(1, VertexFormatElement__Type.SHORT, VertexFormatElement__Usage.UV, 2);
            this.format.add(var2);
        }

        this.brightness = var1;
    }

    public void color(float var1, float var2, float var3) {
        this.color((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F));
    }

    public void color(float var1, float var2, float var3, float var4) {
        this.color((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
    }

    public void color(int var1, int var2, int var3) {
        this.color(var1, var2, var3, 255);
    }

    public void lightColor(int var1, int var2, int var3, int var4) {
        int var5 = (this.vertexCount - 4) * (this.format.getVertexSize() / 4) + this.format.getUvOffset(1) / 4;
        int var6 = this.format.getVertexSize() >> 2;
        this.intBuffer.put(var5, var1);
        this.intBuffer.put(var5 + var6, var2);
        this.intBuffer.put(var5 + var6 * 2, var3);
        this.intBuffer.put(var5 + var6 * 3, var4);
    }

    public void postPosition(double var1, double var3, double var5) {
        if (this.index >= this.size - this.format.getVertexSize()) {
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

    private int getColorIndex(int var1) {
        return ((this.vertexCount - var1) * this.format.getVertexSize() + this.format.getColorOffset()) / 4;
    }

    public void multiplyColor(float var1, float var2, float var3, int var4) {
        int var5 = this.getColorIndex(var4);
        int var6 = this.intBuffer.get(var5);
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            int var7 = (int)((var6 & 0xFF) * var1);
            int var8 = (int)((var6 >> 8 & 0xFF) * var2);
            int var9 = (int)((var6 >> 16 & 0xFF) * var3);
            var6 &= -16777216;
            var6 |= var9 << 16 | var8 << 8 | var7;
        } else {
            int var13 = (int)((this.color >> 24 & 0xFF) * var1);
            int var14 = (int)((this.color >> 16 & 0xFF) * var2);
            int var15 = (int)((this.color >> 8 & 0xFF) * var3);
            var6 &= 255;
            var6 |= var13 << 24 | var14 << 16 | var15 << 8;
        }

        if (this.uncolored) {
            var6 = -1;
        }

        this.intBuffer.put(var5, var6);
    }

    private void setColor(int var1, int var2) {
        int var3 = this.getColorIndex(var2);
        int var4 = var1 >> 16 & 0xFF;
        int var5 = var1 >> 8 & 0xFF;
        int var6 = var1 & 0xFF;
        int var7 = var1 >> 24 & 0xFF;
        this.setColor(var3, var4, var5, var6, var7);
    }

    public void setColor(float var1, float var2, float var3, int var4) {
        int var5 = this.getColorIndex(var4);
        int var6 = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        int var7 = MathHelper.clamp((int)(var2 * 255.0F), 0, 255);
        int var8 = MathHelper.clamp((int)(var3 * 255.0F), 0, 255);
        this.setColor(var5, var6, var7, var8, 255);
    }

    private void setColor(int var1, int var2, int var3, int var4, int var5) {
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.intBuffer.put(var1, var5 << 24 | var4 << 16 | var3 << 8 | var2);
        } else {
            this.intBuffer.put(var1, var2 << 24 | var3 << 16 | var4 << 8 | var5);
        }
    }

    public void color(int var1, int var2, int var3, int var4) {
        if (!this.uncolored) {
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

            if (!this.format.hasColor()) {
                VertexFormatElement var5 = new VertexFormatElement(0, VertexFormatElement__Type.UBYTE, VertexFormatElement__Usage.COLOR, 4);
                this.format.add(var5);
            }

            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.color = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.color = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void color(byte var1, byte var2, byte var3) {
        this.color(var1 & 255, var2 & 255, var3 & 255);
    }

    public void vertex(double var1, double var3, double var5, double var7, double var9) {
        this.texture(var7, var9);
        this.vertex(var1, var3, var5);
    }

    public void format(VertexFormat var1) {
        this.format = new VertexFormat(var1);
    }

    public void vertices(int[] var1) {
        int var2 = this.format.getVertexSize() / 4;
        this.vertexCount += var1.length / var2;
        ((Buffer)this.intBuffer).position(this.index);
        this.intBuffer.put(var1);
        this.index += var1.length;
    }

    public void vertex(double var1, double var3, double var5) {
        if (this.index >= this.size - this.format.getVertexSize()) {
            this.grow(2097152);
        }

        for (VertexFormatElement var9 : this.format.getElements()) {
            int var10 = var9.getFormatSize() >> 2;
            int var11 = this.index + var10;
            switch (var9.getUsage()) {
                case POSITION:
                    this.intBuffer.put(var11, Float.floatToRawIntBits((float)(var1 + this.offsetX)));
                    this.intBuffer.put(var11 + 1, Float.floatToRawIntBits((float)(var3 + this.offsetY)));
                    this.intBuffer.put(var11 + 2, Float.floatToRawIntBits((float)(var5 + this.offsetZ)));
                    break;
                case COLOR:
                    this.intBuffer.put(var11, this.color);
                    break;
                case UV:
                    if (var9.getIndex() == 0) {
                        this.intBuffer.put(var11, Float.floatToRawIntBits((float)this.u));
                        this.intBuffer.put(var11 + 1, Float.floatToRawIntBits((float)this.v));
                    } else {
                        this.intBuffer.put(var11, this.brightness);
                    }
                    break;
                case NORMAL:
                    this.intBuffer.put(var11, this.normals);
            }
        }

        this.index = this.index + (this.format.getVertexSize() >> 2);
        this.vertexCount++;
    }

    public void color(int var1) {
        int var2 = var1 >> 16 & 0xFF;
        int var3 = var1 >> 8 & 0xFF;
        int var4 = var1 & 0xFF;
        this.color(var2, var3, var4);
    }

    public void color(int var1, int var2) {
        int var3 = var1 >> 16 & 0xFF;
        int var4 = var1 >> 8 & 0xFF;
        int var5 = var1 & 0xFF;
        this.color(var3, var4, var5, var2);
    }

    public void uncolored() {
        this.uncolored = true;
    }

    public void normal(float var1, float var2, float var3) {
        if (!this.format.hasNormal()) {
            VertexFormatElement var4 = new VertexFormatElement(0, VertexFormatElement__Type.BYTE, VertexFormatElement__Usage.NORMAL, 3);
            this.format.add(var4);
            this.format.add(new VertexFormatElement(0, VertexFormatElement__Type.UBYTE, VertexFormatElement__Usage.PADDING, 1));
        }

        byte var7 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        this.normals = var7 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
    }

    public void postNormal(float var1, float var2, float var3) {
        byte var4 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        int var7 = this.format.getVertexSize() >> 2;
        int var8 = (this.vertexCount - 4) * var7 + this.format.getNormalOffset() / 4;
        this.normals = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
        this.intBuffer.put(var8, this.normals);
        this.intBuffer.put(var8 + var7, this.normals);
        this.intBuffer.put(var8 + var7 * 2, this.normals);
        this.intBuffer.put(var8 + var7 * 3, this.normals);
    }

    public void offset(double var1, double var3, double var5) {
        this.offsetX = var1;
        this.offsetY = var3;
        this.offsetZ = var5;
    }

    public int end() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }

        this.building = false;
        if (this.vertexCount > 0) {
            ((Buffer)this.byteBuffer).position(0);
            ((Buffer)this.byteBuffer).limit(this.index * 4);
        }

        this.limit = this.index * 4;
        return this.limit;
    }

    public int getLimit() {
        return this.limit;
    }

    public ByteBuffer getBuffer() {
        return this.byteBuffer;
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

    public void setQuadColor(int var1) {
        for (int var2 = 0; var2 < 4; var2++) {
            this.setColor(var1, var2 + 1);
        }
    }

    public void setQuadColor(float var1, float var2, float var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            this.setColor(var1, var2, var3, var4 + 1);
        }
    }
}

