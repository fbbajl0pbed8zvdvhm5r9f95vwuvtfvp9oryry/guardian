package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.List;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferElementComparator;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Tesselator {
    private static final int f_18235481 = Float.floatToRawIntBits(1.0F);
    private ByteBuffer byteBuffer;
    private IntBuffer intBuffer;
    private int[] vertexBuffer;
    private int vertexCount;
    private double u;
    private double v;
    private int brightness;
    private int color;
    private int f_84737143;
    private int f_92320002;
    private int f_57352661;
    private int f_95395980;
    private boolean colored;
    private boolean textured;
    private boolean hasBrightness;
    private boolean hasNormals;
    private int index;
    private int nextVertexCount;
    private boolean uncolored;
    private int drawMode;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int normals;
    private VertexFormat format;
    public static final Tesselator INSTANCE = new Tesselator(2097152);
    private boolean tesselating;
    private int size;

    private Tesselator(int var1) {
        this.size = var1;
        this.byteBuffer = MemoryTracker.createByteBuffer(var1 * 4);
        this.intBuffer = this.byteBuffer.asIntBuffer();
        this.vertexBuffer = new int[var1];
        this.format = new VertexFormat();
        this.format.add(new VertexFormatElement(0, 0, 0, 3));
    }

    public int end() {
        if (!this.tesselating) {
            throw new IllegalStateException("Not tesselating!");
        }

        this.tesselating = false;
        boolean var1 = false;
        if (this.vertexCount > 0) {
            ((Buffer)this.intBuffer).clear();
            this.intBuffer.put(this.vertexBuffer, 0, this.index);
            ((Buffer)this.byteBuffer).position(0);
            ((Buffer)this.byteBuffer).limit(this.index * 4);
            int var2 = this.format.getVertexSize();
            List var3 = this.format.getElements();

            for (VertexFormatElement var5 : var3) {
                int var6 = var5.getUsage();
                int var7 = var5.getIndex();
                switch (var6) {
                    case 0:
                        ((Buffer)this.byteBuffer).position(var5.getFormatSize());
                        GL11.glVertexPointer(var5.getCount(), var5.getGlCode(), var2, this.byteBuffer);
                        GL11.glEnableClientState(32884);
                        break;
                    case 1:
                        ((Buffer)this.byteBuffer).position(var5.getFormatSize());
                        GL11.glNormalPointer(var5.getGlCode(), var2, this.byteBuffer);
                        GL11.glEnableClientState(32885);
                        break;
                    case 2:
                        ((Buffer)this.byteBuffer).position(var5.getFormatSize());
                        GL11.glColorPointer(var5.getCount(), var5.getGlCode(), var2, this.byteBuffer);
                        GL11.glEnableClientState(32886);
                        break;
                    case 3:
                        ((Buffer)this.byteBuffer).position(var5.getFormatSize());
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var7);
                        GL11.glTexCoordPointer(var5.getCount(), var5.getGlCode(), var2, this.byteBuffer);
                        GL11.glEnableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                }
            }

            GL11.glDrawArrays(this.drawMode, 0, this.vertexCount);

            for (VertexFormatElement var10 : var3) {
                int var11 = var10.getUsage();
                int var12 = var10.getIndex();
                switch (var11) {
                    case 0:
                        GL11.glDisableClientState(32884);
                        break;
                    case 1:
                        GL11.glDisableClientState(32885);
                        break;
                    case 2:
                        GL11.glDisableClientState(32886);
                        break;
                    case 3:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var12);
                        GL11.glDisableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                }
            }
        }

        int var8 = this.index * 4;
        this.clear();
        return var8;
    }

    public TesselatorState buildState(float var1, float var2, float var3) {
        int[] var4 = new int[this.index];
        PriorityQueue var5 = new PriorityQueue(
            this.index,
            new BufferElementComparator(
                this.vertexBuffer, (float)(var1 + this.offsetX), (float)(var2 + this.offsetY), (float)(var3 + this.offsetZ), this.format.getVertexSize() >> 2
            )
        );
        int var6 = this.format.getVertexSize();

        for (int var7 = 0; var7 < this.index; var7 += var6) {
            var5.add(var7);
        }

        for (int var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
                var4[var10 + var9] = this.vertexBuffer[var8 + var9];
            }
        }

        System.arraycopy(var4, 0, this.vertexBuffer, 0, var4.length);
        return new TesselatorState(
            var4, this.index, this.vertexCount, this.textured, this.hasBrightness, this.hasNormals, this.colored, new VertexFormat(this.format)
        );
    }

    public void setState(TesselatorState var1) {
        System.arraycopy(var1.getBuffer(), 0, this.vertexBuffer, 0, var1.getBuffer().length);
        this.index = var1.getIndex();
        this.vertexCount = var1.getVertexCount();
        this.textured = var1.hasTexture();
        this.hasBrightness = var1.hasBrightness();
        this.colored = var1.hasColor();
        this.hasNormals = var1.hasNormals();
        this.format = new VertexFormat(var1.getFormat());
    }

    private void clear() {
        this.vertexCount = 0;
        ((Buffer)this.byteBuffer).clear();
        this.index = 0;
        this.format.clear();
        this.format.add(new VertexFormatElement(0, 0, 0, 3));
        this.nextVertexCount = 0;
        this.f_84737143 = -1;
        this.f_57352661 = -1;
        this.f_92320002 = -1;
        this.f_95395980 = -1;
    }

    public void begin() {
        this.begin(7);
    }

    public void begin(int var1) {
        if (this.tesselating) {
            throw new IllegalStateException("Already tesselating!");
        }

        this.tesselating = true;
        this.clear();
        this.drawMode = var1;
        this.hasNormals = false;
        this.colored = false;
        this.textured = false;
        this.hasBrightness = false;
        this.uncolored = false;
    }

    public void texture(double var1, double var3) {
        if (!this.textured && !this.hasBrightness) {
            VertexFormatElement var5 = new VertexFormatElement(0, 0, 3, 2);
            this.format.add(var5);
            this.f_92320002 = var5.getFormatSize();
        }

        this.textured = true;
        this.u = var1;
        this.v = var3;
    }

    public void brightness(int var1) {
        if (!this.hasBrightness) {
            if (!this.textured) {
                this.format.add(new VertexFormatElement(0, 0, 3, 2));
            }

            VertexFormatElement var2 = new VertexFormatElement(1, 4, 3, 2);
            this.format.add(var2);
            this.f_57352661 = var2.getFormatSize();
        }

        this.hasBrightness = true;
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

    public void position(int var1, int var2, int var3, int var4) {
        int var5 = (this.vertexCount - 4) * (this.format.getVertexSize() >> 2) + this.f_57352661;
        int var6 = this.format.getVertexSize() >> 2;
        this.vertexBuffer[var5] = var1;
        this.vertexBuffer[var5 + var6] = var2;
        this.vertexBuffer[var5 + var6 * 2] = var3;
        this.vertexBuffer[var5 + var6 * 3] = var4;
    }

    public void texture(Sprite var1) {
        int var2 = this.format.getVertexSize() >> 2;
        int var3 = (this.vertexCount - 4) * var2 + this.f_92320002;

        for (int var4 = 0; var4 < 4; var4++) {
            int var5 = var3 + var4 * var2;
            int var6 = var5 + 1;
            this.vertexBuffer[var5] = Float.floatToRawIntBits(var1.getU(Float.intBitsToFloat(this.vertexBuffer[var5])));
            this.vertexBuffer[var6] = Float.floatToRawIntBits(var1.getV(Float.intBitsToFloat(this.vertexBuffer[var6])));
        }
    }

    public void postPosition(double var1, double var3, double var5) {
        int var7 = this.format.getVertexSize() >> 2;
        int var8 = (this.vertexCount - 4) * var7;

        for (int var9 = 0; var9 < 4; var9++) {
            int var10 = var8 + var9 * var7;
            int var11 = var10 + 1;
            int var12 = var11 + 1;
            this.vertexBuffer[var10] = Float.floatToRawIntBits((float)(var1 + this.offsetX) + Float.intBitsToFloat(this.vertexBuffer[var10]));
            this.vertexBuffer[var11] = Float.floatToRawIntBits((float)(var3 + this.offsetY) + Float.intBitsToFloat(this.vertexBuffer[var11]));
            this.vertexBuffer[var12] = Float.floatToRawIntBits((float)(var5 + this.offsetZ) + Float.intBitsToFloat(this.vertexBuffer[var12]));
        }
    }

    public void multiplyColor(float var1, float var2, float var3, int var4) {
        int var5 = (this.vertexCount - var4) * (this.format.getVertexSize() >> 2) + this.f_84737143;
        int var6 = this.vertexBuffer[var5];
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

        this.vertexBuffer[var5] = var6;
    }

    public void setColor(float var1, float var2, float var3, int var4, int var5) {
        int var6 = (this.vertexCount - var5) * (this.format.getVertexSize() >> 2) + this.f_84737143;
        int var7 = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        int var8 = MathHelper.clamp((int)(var2 * 255.0F), 0, 255);
        int var9 = MathHelper.clamp((int)(var3 * 255.0F), 0, 255);
        int var10 = MathHelper.clamp((int)(var4 * 255.0F), 0, 255);
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.vertexBuffer[var6] = var10 << 24 | var9 << 16 | var8 << 8 | var7;
        } else {
            this.vertexBuffer[var6] = var7 << 24 | var8 << 16 | var9 << 8 | var10;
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

            if (!this.colored) {
                VertexFormatElement var5 = new VertexFormatElement(0, 1, 2, 4);
                this.format.add(var5);
                this.f_84737143 = var5.getFormatSize() >> 2;
            }

            this.colored = true;
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.color = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.color = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void vertex(double var1, double var3, double var5, double var7, double var9) {
        this.texture(var7, var9);
        this.vertex(var1, var3, var5);
    }

    public void format(VertexFormat var1) {
        this.format = new VertexFormat(var1);

        for (int var2 = 0; var2 < var1.getElementCount(); var2++) {
            VertexFormatElement var3 = var1.getElement(var2);
            switch (var3.getUsage()) {
                case 1:
                    this.hasNormals = true;
                    this.f_95395980 = var3.getFormatSize() >> 2;
                    break;
                case 2:
                    this.colored = true;
                    this.f_84737143 = var3.getFormatSize() >> 2;
                    break;
                case 3:
                    if (var3.getIndex() == 0) {
                        this.textured = true;
                        this.f_92320002 = var3.getFormatSize() >> 2;
                    } else if (var3.getIndex() == 1) {
                        this.hasBrightness = true;
                        this.f_57352661 = var3.getFormatSize() >> 2;
                    }
            }
        }
    }

    public void vertices(int[] var1) {
        int var2 = this.format.getVertexSize() >> 2;
        this.nextVertexCount += var1.length / var2;
        this.vertexCount += var1.length / var2;
        System.arraycopy(var1, 0, this.vertexBuffer, this.index, var1.length);
        this.index += var1.length;
        if (this.vertexCount % 4 == 0 && this.index >= this.size - this.format.getVertexSize()) {
            this.end();
            this.tesselating = true;
        }
    }

    public void vertex(double var1, double var3, double var5) {
        this.nextVertexCount++;

        for (VertexFormatElement var9 : this.format.getElements()) {
            int var10 = var9.getFormatSize() >> 2;
            switch (var9.getUsage()) {
                case 0:
                    this.vertexBuffer[this.index + var10 + 0] = Float.floatToRawIntBits((float)(var1 + this.offsetX));
                    this.vertexBuffer[this.index + var10 + 1] = Float.floatToRawIntBits((float)(var3 + this.offsetY));
                    this.vertexBuffer[this.index + var10 + 2] = Float.floatToRawIntBits((float)(var5 + this.offsetZ));
                    break;
                case 1:
                    this.vertexBuffer[this.index + var10 + 0] = this.normals;
                    break;
                case 2:
                    this.vertexBuffer[this.index + var10 + 0] = this.color;
                    break;
                case 3:
                    if (var9.getIndex() == 0) {
                        this.vertexBuffer[this.index + var10 + 0] = Float.floatToRawIntBits((float)this.u);
                        this.vertexBuffer[this.index + var10 + 1] = Float.floatToRawIntBits((float)this.v);
                    } else {
                        this.vertexBuffer[this.index + var10 + 0] = this.brightness;
                    }
            }
        }

        this.index = this.index + (this.format.getVertexSize() >> 2);
        this.vertexCount++;
        if (this.vertexCount % 4 == 0 && this.index >= this.size - this.format.getVertexSize()) {
            this.end();
            this.tesselating = true;
        }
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
        if (!this.hasNormals) {
            VertexFormatElement var4 = new VertexFormatElement(0, 2, 1, 3);
            this.f_95395980 = var4.getFormatSize();
            this.format.add(var4);
            this.format.add(new VertexFormatElement(0, 1, 6, 1));
        }

        this.hasNormals = true;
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
        int var8 = (this.vertexCount - 4) * var7 + this.f_95395980;
        this.normals = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
        this.vertexBuffer[var8] = this.normals;
        this.vertexBuffer[var8 + var7] = this.normals;
        this.vertexBuffer[var8 + var7 * 2] = this.normals;
        this.vertexBuffer[var8 + var7 * 3] = this.normals;
    }

    public void offset(double var1, double var3, double var5) {
        this.offsetX = var1;
        this.offsetY = var3;
        this.offsetZ = var5;
    }

    public void addOffset(float var1, float var2, float var3) {
        this.offsetX += var1;
        this.offsetY += var2;
        this.offsetZ += var3;
    }
}

