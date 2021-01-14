package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Matrix4f;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class Uniform extends AbstractUniform implements AutoCloseable {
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
            this.intValues = MemoryUtil.memAllocInt(j);
            this.floatValues = null;
        } else {
            this.intValues = null;
            this.floatValues = MemoryUtil.memAllocFloat(j);
        }

        this.location = -1;
        this.markDirty();
    }

    public static int glGetUniformLocation(int program, CharSequence name) {
        return GlStateManager._glGetUniformLocation(program, name);
    }

    public static void uploadInteger(int location, int value) {
        RenderSystem.glUniform1i(location, value);
    }

    public static int glGetAttribLocation(int program, CharSequence name) {
        return GlStateManager._glGetAttribLocation(program, name);
    }

    @Override
    public void close() {
        if (this.intValues != null) {
            MemoryUtil.memFree(this.intValues);
        }

        if (this.floatValues != null) {
            MemoryUtil.memFree(this.floatValues);
        }
    }

    private void markDirty() {
        this.dirty = true;
        if (this.parent != null) {
            this.parent.markDirty();
        }
    }

    public static int getTypeFromString(String typeName) {
        int i = -1;
        if ("int".equals(typeName)) {
            i = 0;
        } else if ("float".equals(typeName)) {
            i = 4;
        } else if (typeName.startsWith("matrix")) {
            if (typeName.endsWith("2x2")) {
                i = 8;
            } else if (typeName.endsWith("3x3")) {
                i = 9;
            } else if (typeName.endsWith("4x4")) {
                i = 10;
            }
        }

        return i;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void set(float x) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, x);
        this.markDirty();
    }

    @Override
    public void set(float x, float y) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, x);
        this.floatValues.put(1, y);
        this.markDirty();
    }

    @Override
    public void set(float x, float y, float z) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(0, x);
        this.floatValues.put(1, y);
        this.floatValues.put(2, z);
        this.markDirty();
    }

    @Override
    public void set(float x, float y, float z, float w) {
        ((Buffer)this.floatValues).position(0);
        this.floatValues.put(x);
        this.floatValues.put(y);
        this.floatValues.put(z);
        this.floatValues.put(w);
        ((Buffer)this.floatValues).flip();
        this.markDirty();
    }

    @Override
    public void setSafe(float x, float y, float z, float w) {
        ((Buffer)this.floatValues).position(0);
        if (this.type >= 4) {
            this.floatValues.put(0, x);
        }

        if (this.type >= 5) {
            this.floatValues.put(1, y);
        }

        if (this.type >= 6) {
            this.floatValues.put(2, z);
        }

        if (this.type >= 7) {
            this.floatValues.put(3, w);
        }

        this.markDirty();
    }

    @Override
    public void setSafe(int x, int y, int z, int w) {
        ((Buffer)this.intValues).position(0);
        if (this.type >= 0) {
            this.intValues.put(0, x);
        }

        if (this.type >= 1) {
            this.intValues.put(1, y);
        }

        if (this.type >= 2) {
            this.intValues.put(2, z);
        }

        if (this.type >= 3) {
            this.intValues.put(3, w);
        }

        this.markDirty();
    }

    @Override
    public void set(float[] valueArray) {
        if (valueArray.length < this.count) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.count, valueArray.length);
        } else {
            ((Buffer)this.floatValues).position(0);
            this.floatValues.put(valueArray);
            ((Buffer)this.floatValues).position(0);
            this.markDirty();
        }
    }

    @Override
    public void set(Matrix4f matrix) {
        ((Buffer)this.floatValues).position(0);
        matrix.store(this.floatValues);
        this.markDirty();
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
                LOGGER.warn("Uniform.upload called, but type value ({}) is not a valid type. Ignoring.", this.type);
                return;
            }

            this.uploadAsMatrix();
        }
    }

    private void uploadAsInteger() {
        ((Buffer)this.floatValues).clear();
        switch (this.type) {
            case 0:
                RenderSystem.glUniform1(this.location, this.intValues);
                break;
            case 1:
                RenderSystem.glUniform2(this.location, this.intValues);
                break;
            case 2:
                RenderSystem.glUniform3(this.location, this.intValues);
                break;
            case 3:
                RenderSystem.glUniform4(this.location, this.intValues);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value ({}) is  not in the range of 1 to 4. Ignoring.", this.count);
        }
    }

    private void uploadAsFloat() {
        ((Buffer)this.floatValues).clear();
        switch (this.type) {
            case 4:
                RenderSystem.glUniform1(this.location, this.floatValues);
                break;
            case 5:
                RenderSystem.glUniform2(this.location, this.floatValues);
                break;
            case 6:
                RenderSystem.glUniform3(this.location, this.floatValues);
                break;
            case 7:
                RenderSystem.glUniform4(this.location, this.floatValues);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value ({}) is not in the range of 1 to 4. Ignoring.", this.count);
        }
    }

    private void uploadAsMatrix() {
        ((Buffer)this.floatValues).clear();
        switch (this.type) {
            case 8:
                RenderSystem.glUniformMatrix2(this.location, false, this.floatValues);
                break;
            case 9:
                RenderSystem.glUniformMatrix3(this.location, false, this.floatValues);
                break;
            case 10:
                RenderSystem.glUniformMatrix4(this.location, false, this.floatValues);
        }
    }
}

