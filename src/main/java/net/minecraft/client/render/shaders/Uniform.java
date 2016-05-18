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

    public Uniform(String string, int i, int j, Effect effect) {
        this.name = string;
        this.count = j;
        this.type = i;
        this.parent = effect;
        if (i <= 3) {
            this.intValues = BufferUtils.createIntBuffer(j);
            this.floatValues = null;
        } else {
            this.intValues = null;
            this.floatValues = BufferUtils.createFloatBuffer(j);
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

    public static int getTypeFromString(String string) {
        int i = -1;
        if ("int".equals(string)) {
            i = 0;
        } else if ("float".equals(string)) {
            i = 4;
        } else if (string.startsWith("matrix")) {
            if (string.endsWith("2x2")) {
                i = 8;
            } else if (string.endsWith("3x3")) {
                i = 9;
            } else if (string.endsWith("4x4")) {
                i = 10;
            }
        }

        return i;
    }

    public void setLocation(int i) {
        this.location = i;
    }

    public String getName() {
        return this.name;
    }

    public void set(float f) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, f);
        this.markDirty();
    }

    public void set(float f, float g) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.markDirty();
    }

    public void set(float f, float g, float h) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.floatValues.put(2, h);
        this.markDirty();
    }

    public void set(float f, float g, float h, float i) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(f);
        this.floatValues.put(g);
        this.floatValues.put(h);
        this.floatValues.put(i);
        ((Buffer)this.floatValues).flip();
        this.markDirty();
    }

    public void setSafe(float f, float g, float h, float i) {
        ((Buffer)this.floatValues).position(0);
        if (this.type >= 4) {
            this.floatValues.put(0, f);
        }

        if (this.type >= 5) {
            this.floatValues.put(1, g);
        }

        if (this.type >= 6) {
            this.floatValues.put(2, h);
        }

        if (this.type >= 7) {
            this.floatValues.put(3, i);
        }

        this.markDirty();
    }

    public void setSafe(int i, int j, int k, int l) {
        ((Buffer)this.intValues).position(0);
        if (this.type >= 0) {
            this.intValues.put(0, i);
        }

        if (this.type >= 1) {
            this.intValues.put(1, j);
        }

        if (this.type >= 2) {
            this.intValues.put(2, k);
        }

        if (this.type >= 3) {
            this.intValues.put(3, l);
        }

        this.markDirty();
    }

    public void set(float[] fs) {
        if (fs.length < this.count) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.count, fs.length);
        } else {
            ((Buffer)this.floatValues).position(0);
            this.floatValues.put(fs);
            ((Buffer)this.floatValues).position(0);
            this.markDirty();
        }
    }

    public void set(
        float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, float r, float s, float t, float u
    ) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.floatValues.put(2, h);
        this.floatValues.put(3, i);
        this.floatValues.put(4, j);
        this.floatValues.put(5, k);
        this.floatValues.put(6, l);
        this.floatValues.put(7, m);
        this.floatValues.put(8, n);
        this.floatValues.put(9, o);
        this.floatValues.put(10, p);
        this.floatValues.put(11, q);
        this.floatValues.put(12, r);
        this.floatValues.put(13, s);
        this.floatValues.put(14, t);
        this.floatValues.put(15, u);
        this.markDirty();
    }

    public void set(Matrix4f matrix4f) {
        this.set(
            matrix4f.m00,
            matrix4f.m01,
            matrix4f.m02,
            matrix4f.m03,
            matrix4f.m10,
            matrix4f.m11,
            matrix4f.m12,
            matrix4f.m13,
            matrix4f.m20,
            matrix4f.m21,
            matrix4f.m22,
            matrix4f.m23,
            matrix4f.m30,
            matrix4f.m31,
            matrix4f.m32,
            matrix4f.m33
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
                LOGGER.warn("Uniform.upload called, but type value ({}) is not a valid type. Ignoring.", new Object[]{this.type});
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
                LOGGER.warn("Uniform.upload called, but count value ({}) is  not in the range of 1 to 4. Ignoring.", new Object[]{this.count});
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
                LOGGER.warn("Uniform.upload called, but count value ({}) is not in the range of 1 to 4. Ignoring.", new Object[]{this.count});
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

