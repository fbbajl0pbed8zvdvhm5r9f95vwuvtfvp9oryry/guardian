package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1861;
import net.minecraft.client.class_1863;
import net.minecraft.client.util.GlAllocationUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Tessellator {
    private ByteBuffer buffer;
    private IntBuffer bufferInt;
    private FloatBuffer bufferFloat;
    private ShortBuffer bufferShort;
    private int[] array;
    private int count;
    private double u;
    private double v;
    private int light;
    private int color;
    private boolean hasColor;
    private boolean hasTexture;
    private boolean hasLight;
    private boolean hasNormal;
    private int arrayIdx;
    private int vertexCount;
    private boolean fixedColor;
    private int format;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int normal;
    public static final Tessellator INSTANCE = new Tessellator(2097152);
    private boolean tessellating;
    private int bufferCapacity;

    private Tessellator(int var1) {
        this.bufferCapacity = var1;
        this.buffer = GlAllocationUtils.allocateByteBuffer(var1 * 4);
        this.bufferInt = this.buffer.asIntBuffer();
        this.bufferFloat = this.buffer.asFloatBuffer();
        this.bufferShort = this.buffer.asShortBuffer();
        this.array = new int[var1];
    }

    public int end() {
        if (!this.tessellating) {
            throw new IllegalStateException("Not tesselating!");
        }

        this.tessellating = false;
        if (this.count > 0) {
            ((Buffer)this.bufferInt).clear();
            this.bufferInt.put(this.array, 0, this.arrayIdx);
            ((Buffer)this.buffer).position(0);
            ((Buffer)this.buffer).limit(this.arrayIdx * 4);
            if (this.hasTexture) {
                ((Buffer)this.bufferFloat).position(3);
                GL11.glTexCoordPointer(2, 32, this.bufferFloat);
                GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            }

            if (this.hasLight) {
                GLX.gl13ClientActiveTexture(GLX.lightmapTextureUnit);
                ((Buffer)this.bufferShort).position(14);
                GL11.glTexCoordPointer(2, 32, this.bufferShort);
                GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                GLX.gl13ClientActiveTexture(GLX.textureUnit);
            }

            if (this.hasColor) {
                ((Buffer)this.buffer).position(20);
                GL11.glColorPointer(4, true, 32, this.buffer);
                GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
            }

            if (this.hasNormal) {
                ((Buffer)this.buffer).position(24);
                GL11.glNormalPointer(32, this.buffer);
                GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
            }

            ((Buffer)this.bufferFloat).position(0);
            GL11.glVertexPointer(3, 32, this.bufferFloat);
            GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GL11.glDrawArrays(this.format, 0, this.count);
            GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
            if (this.hasTexture) {
                GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            }

            if (this.hasLight) {
                GLX.gl13ClientActiveTexture(GLX.lightmapTextureUnit);
                GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                GLX.gl13ClientActiveTexture(GLX.textureUnit);
            }

            if (this.hasColor) {
                GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
            }

            if (this.hasNormal) {
                GL11.glDisableClientState(GL11.GL_NORMAL_ARRAY);
            }
        }

        int var1 = this.arrayIdx * 4;
        this.reset();
        return var1;
    }

    public class_1863 method_6903(float var1, float var2, float var3) {
        int[] var4 = new int[this.arrayIdx];
        PriorityQueue var5 = new PriorityQueue(
            this.arrayIdx, new class_1861(this.array, var1 + (float)this.offsetX, var2 + (float)this.offsetY, var3 + (float)this.offsetZ)
        );
        byte var6 = 32;

        for (byte var7 = 0; var7 < this.arrayIdx; var7 += var6) {
            var5.add(Integer.valueOf(var7));
        }

        for (byte var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
                var4[var10 + var9] = this.array[var8 + var9];
            }
        }

        System.arraycopy(var4, 0, this.array, 0, var4.length);
        return new class_1863(var4, this.arrayIdx, this.count, this.hasTexture, this.hasLight, this.hasNormal, this.hasColor);
    }

    public void method_6904(class_1863 var1) {
        System.arraycopy(var1.method_6905(), 0, this.array, 0, var1.method_6905().length);
        this.arrayIdx = var1.method_6906();
        this.count = var1.method_6907();
        this.hasTexture = var1.method_6908();
        this.hasLight = var1.method_6909();
        this.hasColor = var1.method_6911();
        this.hasNormal = var1.method_6910();
    }

    private void reset() {
        this.count = 0;
        ((Buffer)this.buffer).clear();
        this.arrayIdx = 0;
        this.vertexCount = 0;
    }

    public void begin() {
        this.begin(7);
    }

    public void begin(int var1) {
        if (this.tessellating) {
            throw new IllegalStateException("Already tesselating!");
        }

        this.tessellating = true;
        this.reset();
        this.format = var1;
        this.hasNormal = false;
        this.hasColor = false;
        this.hasTexture = false;
        this.hasLight = false;
        this.fixedColor = false;
    }

    public void texture(double var1, double var3) {
        this.hasTexture = true;
        this.u = var1;
        this.v = var3;
    }

    public void setLight(int var1) {
        this.hasLight = true;
        this.light = var1;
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
        if (!this.fixedColor) {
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

            this.hasColor = true;
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.color = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.color = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void method_6902(byte var1, byte var2, byte var3) {
        this.color(var1 & 255, var2 & 255, var3 & 255);
    }

    public void vertex(double var1, double var3, double var5, double var7, double var9) {
        this.texture(var7, var9);
        this.vertex(var1, var3, var5);
    }

    public void vertex(double var1, double var3, double var5) {
        this.vertexCount++;
        if (this.hasTexture) {
            this.array[this.arrayIdx + 3] = Float.floatToRawIntBits((float)this.u);
            this.array[this.arrayIdx + 4] = Float.floatToRawIntBits((float)this.v);
        }

        if (this.hasLight) {
            this.array[this.arrayIdx + 7] = this.light;
        }

        if (this.hasColor) {
            this.array[this.arrayIdx + 5] = this.color;
        }

        if (this.hasNormal) {
            this.array[this.arrayIdx + 6] = this.normal;
        }

        this.array[this.arrayIdx + 0] = Float.floatToRawIntBits((float)(var1 + this.offsetX));
        this.array[this.arrayIdx + 1] = Float.floatToRawIntBits((float)(var3 + this.offsetY));
        this.array[this.arrayIdx + 2] = Float.floatToRawIntBits((float)(var5 + this.offsetZ));
        this.arrayIdx += 8;
        this.count++;
        if (this.count % 4 == 0 && this.arrayIdx >= this.bufferCapacity - 32) {
            this.end();
            this.tessellating = true;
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

    public void setFixedColor() {
        this.fixedColor = true;
    }

    public void normal(float var1, float var2, float var3) {
        this.hasNormal = true;
        byte var4 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        this.normal = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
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

