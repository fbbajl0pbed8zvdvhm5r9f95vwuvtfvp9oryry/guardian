package net.minecraft.client.render.shaders;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.platform.GLX;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class Uniform {
    private static final Logger LOGGER = LogManager.getLogger();
    private int location;
    private final int count;
    private final int type;
    private final IntBuffer intValues;
    private final FloatBuffer floatValues;
    private final String name;
    private boolean dirty;
    private final Effect parent;

    public Uniform(String var1, int var2, int var3, Effect var4) {
        this.name = var1;
        this.count = var3;
        this.type = var2;
        this.parent = var4;
        if (var2 <= 3) {
            this.intValues = BufferUtils.createIntBuffer(var3);
            this.floatValues = null;
        } else {
            this.intValues = null;
            this.floatValues = BufferUtils.createFloatBuffer(var3);
        }

        this.location = -1;
        this.markDirty();
    }

    private void markDirty() {
        this.dirty = true;
        if (this.parent != null) {
            this.parent.markDirty();
        }
    }

    public static int getTypeFromString(String var0) {
        byte var1 = -1;
        if (var0.equals("int")) {
            var1 = 0;
        } else if (var0.equals("float")) {
            var1 = 4;
        } else if (var0.startsWith("matrix")) {
            if (var0.endsWith("2x2")) {
                var1 = 8;
            } else if (var0.endsWith("3x3")) {
                var1 = 9;
            } else if (var0.endsWith("4x4")) {
                var1 = 10;
            }
        }

        return var1;
    }

    public void setLocation(int var1) {
        this.location = var1;
    }

    public String getName() {
        return this.name;
    }

    public void set(float var1) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, var1);
        this.markDirty();
    }

    public void set(float var1, float var2) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, var1);
        this.floatValues.put(1, var2);
        this.markDirty();
    }

    public void set(float var1, float var2, float var3) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, var1);
        this.floatValues.put(1, var2);
        this.floatValues.put(2, var3);
        this.markDirty();
    }

    public void set(float var1, float var2, float var3, float var4) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(var1);
        this.floatValues.put(var2);
        this.floatValues.put(var3);
        this.floatValues.put(var4);
        ((Buffer)this.floatValues).flip();
        this.markDirty();
    }

    public void setSafe(float var1, float var2, float var3, float var4) {
        ((Buffer)this.floatValues).position(0);
        if (this.type >= 4) {
            this.floatValues.put(0, var1);
        }

        if (this.type >= 5) {
            this.floatValues.put(1, var2);
        }

        if (this.type >= 6) {
            this.floatValues.put(2, var3);
        }

        if (this.type >= 7) {
            this.floatValues.put(3, var4);
        }

        this.markDirty();
    }

    public void setSafe(int var1, int var2, int var3, int var4) {
        ((Buffer)this.intValues).position(0);
        if (this.type >= 0) {
            this.intValues.put(0, var1);
        }

        if (this.type >= 1) {
            this.intValues.put(1, var2);
        }

        if (this.type >= 2) {
            this.intValues.put(2, var3);
        }

        if (this.type >= 3) {
            this.intValues.put(3, var4);
        }

        this.markDirty();
    }

    public void set(float[] var1) {
        if (var1.length < this.count) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected " + this.count + ", got " + var1.length + "). Ignoring.");
        } else {
            ((Buffer)this.floatValues).position(0);
            this.floatValues.put(var1);
            ((Buffer)this.floatValues).position(0);
            this.markDirty();
        }
    }

    public void set(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16
    ) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, var1);
        this.floatValues.put(1, var2);
        this.floatValues.put(2, var3);
        this.floatValues.put(3, var4);
        this.floatValues.put(4, var5);
        this.floatValues.put(5, var6);
        this.floatValues.put(6, var7);
        this.floatValues.put(7, var8);
        this.floatValues.put(8, var9);
        this.floatValues.put(9, var10);
        this.floatValues.put(10, var11);
        this.floatValues.put(11, var12);
        this.floatValues.put(12, var13);
        this.floatValues.put(13, var14);
        this.floatValues.put(14, var15);
        this.floatValues.put(15, var16);
        this.markDirty();
    }

    public void set(Matrix4f var1) {
        this.set(
            var1.m00,
            var1.m01,
            var1.m02,
            var1.m03,
            var1.m10,
            var1.m11,
            var1.m12,
            var1.m13,
            var1.m20,
            var1.m21,
            var1.m22,
            var1.m23,
            var1.m30,
            var1.m31,
            var1.m32,
            var1.m33
        );
    }

    public void upload() {
        if (!this.dirty) {
        }

        this.dirty = false;
        if (this.type <= 3) {
            this.uploadAsInteger();
        } else if (this.type <= 7) {
            this.uploadAsFloat();
        } else {
            if (this.type > 10) {
                LOGGER.warn("Uniform.upload called, but type value (" + this.type + ") is not " + "a valid type. Ignoring.");
                return;
            }

            this.uploadAsMatrix();
        }
    }

    private void uploadAsInteger() {
        switch (this.type) {
            case 0:
                GLX.uniform1(this.location, this.intValues);
                break;
            case 1:
                GLX.uniform2(this.location, this.intValues);
                break;
            case 2:
                GLX.uniform3(this.location, this.intValues);
                break;
            case 3:
                GLX.uniform4(this.location, this.intValues);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value (" + this.count + ") is " + " not in the range of 1 to 4. Ignoring.");
        }
    }

    private void uploadAsFloat() {
        switch (this.type) {
            case 4:
                GLX.uniform1(this.location, this.floatValues);
                break;
            case 5:
                GLX.uniform2(this.location, this.floatValues);
                break;
            case 6:
                GLX.uniform3(this.location, this.floatValues);
                break;
            case 7:
                GLX.uniform4(this.location, this.floatValues);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value (" + this.count + ") is " + "not in the range of 1 to 4. Ignoring.");
        }
    }

    private void uploadAsMatrix() {
        switch (this.type) {
            case 8:
                GLX.uniformMatrix2(this.location, true, this.floatValues);
                break;
            case 9:
                GLX.uniformMatrix3(this.location, true, this.floatValues);
                break;
            case 10:
                GLX.uniformMatrix4(this.location, true, this.floatValues);
        }
    }
}

