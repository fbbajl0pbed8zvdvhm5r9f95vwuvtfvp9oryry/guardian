package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.GlAllocationUtils;
import org.lwjgl.opengl.ARBVertexBufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class Tessellator {
    private static boolean field_1946 = false;
    private static boolean field_1947 = false;
    private ByteBuffer buffer;
    private IntBuffer bufferInt;
    private FloatBuffer bufferFloat;
    private ShortBuffer bufferShort;
    private int[] array;
    private int count = 0;
    private double u;
    private double v;
    private int light;
    private int color;
    private boolean hasColor = false;
    private boolean hasTexture = false;
    private boolean hasLight = false;
    private boolean hasNormal = false;
    private int arrayIdx = 0;
    private int vertexCount = 0;
    private boolean fixedColor = false;
    private int format;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private int normal;
    public static final Tessellator INSTANCE = new Tessellator(2097152);
    private boolean tessellating = false;
    private boolean field_1940 = false;
    private IntBuffer vboBuffer;
    private int field_1942 = 0;
    private int field_1943 = 10;
    private int bufferCapacity;

    private Tessellator(int var1) {
        this.bufferCapacity = var1;
        this.buffer = GlAllocationUtils.allocateByteBuffer(var1 * 4);
        this.bufferInt = this.buffer.asIntBuffer();
        this.bufferFloat = this.buffer.asFloatBuffer();
        this.bufferShort = this.buffer.asShortBuffer();
        this.array = new int[var1];
        this.field_1940 = field_1947 && GLContext.getCapabilities().GL_ARB_vertex_buffer_object;
        if (this.field_1940) {
            this.vboBuffer = GlAllocationUtils.allocateIntBuffer(this.field_1943);
            ARBVertexBufferObject.glGenBuffersARB(this.vboBuffer);
        }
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
            if (this.field_1940) {
                this.field_1942 = (this.field_1942 + 1) % this.field_1943;
                ARBVertexBufferObject.glBindBufferARB(34962, this.vboBuffer.get(this.field_1942));
                ARBVertexBufferObject.glBufferDataARB(34962, this.buffer, 35040);
            }

            if (this.hasTexture) {
                if (this.field_1940) {
                    GL11.glTexCoordPointer(2, 5126, 32, 12L);
                } else {
                    ((Buffer)this.bufferFloat).position(3);
                    GL11.glTexCoordPointer(2, 32, this.bufferFloat);
                }

                GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            }

            if (this.hasLight) {
                GLX.gl13ClientActiveTexture(GLX.lightmapTextureUnit);
                if (this.field_1940) {
                    GL11.glTexCoordPointer(2, 5122, 32, 28L);
                } else {
                    ((Buffer)this.bufferShort).position(14);
                    GL11.glTexCoordPointer(2, 32, this.bufferShort);
                }

                GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                GLX.gl13ClientActiveTexture(GLX.textureUnit);
            }

            if (this.hasColor) {
                if (this.field_1940) {
                    GL11.glColorPointer(4, 5121, 32, 20L);
                } else {
                    ((Buffer)this.buffer).position(20);
                    GL11.glColorPointer(4, true, 32, this.buffer);
                }

                GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
            }

            if (this.hasNormal) {
                if (this.field_1940) {
                    GL11.glNormalPointer(5121, 32, 24L);
                } else {
                    ((Buffer)this.buffer).position(24);
                    GL11.glNormalPointer(32, this.buffer);
                }

                GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
            }

            if (this.field_1940) {
                GL11.glVertexPointer(3, 5126, 32, 0L);
            } else {
                ((Buffer)this.bufferFloat).position(0);
                GL11.glVertexPointer(3, 32, this.bufferFloat);
            }

            GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            if (this.format == 7 && field_1946) {
                GL11.glDrawArrays(4, 0, this.count);
            } else {
                GL11.glDrawArrays(this.format, 0, this.count);
            }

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

    public void vertex(double var1, double var3, double var5, double var7, double var9) {
        this.texture(var7, var9);
        this.vertex(var1, var3, var5);
    }

    public void vertex(double var1, double var3, double var5) {
        this.vertexCount++;
        if (this.format == 7 && field_1946 && this.vertexCount % 4 == 0) {
            for (int var7 = 0; var7 < 2; var7++) {
                int var8 = 8 * (3 - var7);
                if (this.hasTexture) {
                    this.array[this.arrayIdx + 3] = this.array[this.arrayIdx - var8 + 3];
                    this.array[this.arrayIdx + 4] = this.array[this.arrayIdx - var8 + 4];
                }

                if (this.hasLight) {
                    this.array[this.arrayIdx + 7] = this.array[this.arrayIdx - var8 + 7];
                }

                if (this.hasColor) {
                    this.array[this.arrayIdx + 5] = this.array[this.arrayIdx - var8 + 5];
                }

                this.array[this.arrayIdx + 0] = this.array[this.arrayIdx - var8 + 0];
                this.array[this.arrayIdx + 1] = this.array[this.arrayIdx - var8 + 1];
                this.array[this.arrayIdx + 2] = this.array[this.arrayIdx - var8 + 2];
                this.count++;
                this.arrayIdx += 8;
            }
        }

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

