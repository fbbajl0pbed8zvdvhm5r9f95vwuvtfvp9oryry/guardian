package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Uniform extends AbstractUniform implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private int location;
    private final UniformType type;
    private final IntBuffer intValues;
    private final FloatBuffer floatValues;
    private final String name;
    private boolean dirty;

    public Uniform(String string, UniformType uniformType) {
        this.name = string;
        this.type = uniformType;
        if (uniformType.isIntStorage()) {
            this.intValues = MemoryUtil.memAllocInt(uniformType.count());
            this.floatValues = null;
        } else {
            this.intValues = null;
            this.floatValues = MemoryUtil.memAllocFloat(uniformType.count());
        }

        this.location = -1;
    }

    public static int glGetUniformLocation(int i, CharSequence charSequence) {
        return GlStateManager._glGetUniformLocation(i, charSequence);
    }

    public static void uploadInteger(int i, int j) {
        GlStateManager._glUniform1i(i, j);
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

    public void setLocation(int i) {
        this.location = i;
    }

    public String getName() {
        return this.name;
    }

    public UniformType getType() {
        return this.type;
    }

    @Override
    public final void set(float f) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
        this.dirty = true;
    }

    @Override
    public final void set(float f, float g) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.dirty = true;
    }

    @Override
    public final void set(float f, float g, float h) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.floatValues.put(2, h);
        this.dirty = true;
    }

    @Override
    public final void set(Vector3f vector3f) {
        this.floatValues.position(0);
        vector3f.get(this.floatValues);
        this.dirty = true;
    }

    @Override
    public final void set(float f, float g, float h, float i) {
        this.floatValues.position(0);
        this.floatValues.put(f);
        this.floatValues.put(g);
        this.floatValues.put(h);
        this.floatValues.put(i);
        this.floatValues.flip();
        this.dirty = true;
    }

    @Override
    public final void set(int i) {
        this.intValues.position(0);
        this.intValues.put(0, i);
        this.dirty = true;
    }

    @Override
    public final void set(int i, int j, int k) {
        this.intValues.position(0);
        this.intValues.put(0, i);
        this.intValues.put(1, j);
        this.intValues.put(2, k);
        this.dirty = true;
    }

    @Override
    public final void set(float[] fs) {
        if (fs.length < this.type.count()) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.type.count(), fs.length);
        } else {
            this.floatValues.position(0);
            this.floatValues.put(fs);
            this.floatValues.position(0);
            this.dirty = true;
        }
    }

    @Override
    public final void set(int[] is) {
        if (is.length < this.type.count()) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.type.count(), is.length);
        } else {
            this.intValues.position(0);
            this.intValues.put(is);
            this.intValues.position(0);
            this.dirty = true;
        }
    }

    @Override
    public final void set(Matrix4f matrix4f) {
        this.floatValues.position(0);
        matrix4f.get(this.floatValues);
        this.dirty = true;
    }

    public void upload() {
        if (this.dirty) {
            if (this.type.isIntStorage()) {
                switch (this.type) {
                    case INT:
                        GlStateManager._glUniform1(this.location, this.intValues);
                        break;
                    case IVEC3:
                        GlStateManager._glUniform3(this.location, this.intValues);
                }
            } else {
                switch (this.type) {
                    case FLOAT:
                        GlStateManager._glUniform1(this.location, this.floatValues);
                        break;
                    case VEC2:
                        GlStateManager._glUniform2(this.location, this.floatValues);
                        break;
                    case VEC3:
                        GlStateManager._glUniform3(this.location, this.floatValues);
                        break;
                    case VEC4:
                        GlStateManager._glUniform4(this.location, this.floatValues);
                        break;
                    case MATRIX4X4:
                        GlStateManager._glUniformMatrix4(this.location, this.floatValues);
                }
            }

            this.dirty = false;
        }
    }
}

