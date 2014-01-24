package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferElementComparator;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.MemoryTracker;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Tesselator {
    private ByteBuffer byteBuffer;
    private IntBuffer intBuffer;
    private FloatBuffer floatBuffer;
    private ShortBuffer shortBuffer;
    private int[] vertexBuffer;
    private int vertexCount;
    private double u;
    private double v;
    private int brightness;
    private int color;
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
    public static final Tesselator INSTANCE = new Tesselator(2097152);
    private boolean tesselating;
    private int size;

    private Tesselator(int var1) {
        this.size = var1;
        this.byteBuffer = MemoryTracker.createByteBuffer(var1 * 4);
        this.intBuffer = this.byteBuffer.asIntBuffer();
        this.floatBuffer = this.byteBuffer.asFloatBuffer();
        this.shortBuffer = this.byteBuffer.asShortBuffer();
        this.vertexBuffer = new int[var1];
    }

    public int end() {
        if (!this.tesselating) {
            throw new IllegalStateException("Not tesselating!");
        }

        this.tesselating = false;
        if (this.vertexCount > 0) {
            ((Buffer)this.intBuffer).clear();
            this.intBuffer.put(this.vertexBuffer, 0, this.index);
            ((Buffer)this.byteBuffer).position(0);
            ((Buffer)this.byteBuffer).limit(this.index * 4);
            if (this.textured) {
                ((Buffer)this.floatBuffer).position(3);
                GL11.glTexCoordPointer(2, 32, this.floatBuffer);
                GL11.glEnableClientState(32888);
            }

            if (this.hasBrightness) {
                GLX.clientActiveTexture(GLX.GL_TEXTURE1);
                ((Buffer)this.shortBuffer).position(14);
                GL11.glTexCoordPointer(2, 32, this.shortBuffer);
                GL11.glEnableClientState(32888);
                GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            }

            if (this.colored) {
                ((Buffer)this.byteBuffer).position(20);
                GL11.glColorPointer(4, true, 32, this.byteBuffer);
                GL11.glEnableClientState(32886);
            }

            if (this.hasNormals) {
                ((Buffer)this.byteBuffer).position(24);
                GL11.glNormalPointer(32, this.byteBuffer);
                GL11.glEnableClientState(32885);
            }

            ((Buffer)this.floatBuffer).position(0);
            GL11.glVertexPointer(3, 32, this.floatBuffer);
            GL11.glEnableClientState(32884);
            GL11.glDrawArrays(this.drawMode, 0, this.vertexCount);
            GL11.glDisableClientState(32884);
            if (this.textured) {
                GL11.glDisableClientState(32888);
            }

            if (this.hasBrightness) {
                GLX.clientActiveTexture(GLX.GL_TEXTURE1);
                GL11.glDisableClientState(32888);
                GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            }

            if (this.colored) {
                GL11.glDisableClientState(32886);
            }

            if (this.hasNormals) {
                GL11.glDisableClientState(32885);
            }
        }

        int var1 = this.index * 4;
        this.clear();
        return var1;
    }

    public TesselatorState buildState(float var1, float var2, float var3) {
        int[] var4 = new int[this.index];
        PriorityQueue var5 = new PriorityQueue(
            this.index,
            new BufferElementComparator(this.vertexBuffer, (float)(var1 + this.offsetX), (float)(var2 + this.offsetY), (float)(var3 + this.offsetZ))
        );
        byte var6 = 32;

        for (byte var7 = 0; var7 < this.index; var7 += var6) {
            var5.add(Integer.valueOf(var7));
        }

        for (byte var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
                var4[var10 + var9] = this.vertexBuffer[var8 + var9];
            }
        }

        System.arraycopy(var4, 0, this.vertexBuffer, 0, var4.length);
        return new TesselatorState(var4, this.index, this.vertexCount, this.textured, this.hasBrightness, this.hasNormals, this.colored);
    }

    public void setState(TesselatorState var1) {
        System.arraycopy(var1.getBuffer(), 0, this.vertexBuffer, 0, var1.getBuffer().length);
        this.index = var1.getIndex();
        this.vertexCount = var1.getVertexCount();
        this.textured = var1.hasTexture();
        this.hasBrightness = var1.hasBrightness();
        this.colored = var1.hasColor();
        this.hasNormals = var1.hasNormals();
    }

    private void clear() {
        this.vertexCount = 0;
        ((Buffer)this.byteBuffer).clear();
        this.index = 0;
        this.nextVertexCount = 0;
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
        this.textured = true;
        this.u = var1;
        this.v = var3;
    }

    public void brightness(int var1) {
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

    public void vertex(double var1, double var3, double var5) {
        this.nextVertexCount++;
        if (this.textured) {
            this.vertexBuffer[this.index + 3] = Float.floatToRawIntBits((float)this.u);
            this.vertexBuffer[this.index + 4] = Float.floatToRawIntBits((float)this.v);
        }

        if (this.hasBrightness) {
            this.vertexBuffer[this.index + 7] = this.brightness;
        }

        if (this.colored) {
            this.vertexBuffer[this.index + 5] = this.color;
        }

        if (this.hasNormals) {
            this.vertexBuffer[this.index + 6] = this.normals;
        }

        this.vertexBuffer[this.index + 0] = Float.floatToRawIntBits((float)(var1 + this.offsetX));
        this.vertexBuffer[this.index + 1] = Float.floatToRawIntBits((float)(var3 + this.offsetY));
        this.vertexBuffer[this.index + 2] = Float.floatToRawIntBits((float)(var5 + this.offsetZ));
        this.index += 8;
        this.vertexCount++;
        if (this.vertexCount % 4 == 0 && this.index >= this.size - 32) {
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
        this.hasNormals = true;
        byte var4 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        this.normals = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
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

