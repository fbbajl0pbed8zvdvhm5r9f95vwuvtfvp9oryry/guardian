package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringRepresentable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Uniform extends AbstractUniform implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private int location;
    private final Uniform.Type type;
    private final IntBuffer intValues;
    private final FloatBuffer floatValues;
    private final String name;

    public Uniform(String string, Uniform.Type type) {
        this.name = string;
        this.type = type;
        if (type.isIntStorage()) {
            this.intValues = MemoryUtil.memAllocInt(type.count);
            this.floatValues = null;
        } else {
            this.intValues = null;
            this.floatValues = MemoryUtil.memAllocFloat(type.count);
        }

        this.location = -1;
    }

    public static int glGetUniformLocation(int i, CharSequence charSequence) {
        return GlStateManager._glGetUniformLocation(i, charSequence);
    }

    public static void uploadInteger(int i, int j) {
        RenderSystem.glUniform1i(i, j);
    }

    public void setFromConfig(List<Float> list, int i) {
        float[] fs = new float[Math.max(i, 16)];
        if (list.size() == 1) {
            Arrays.fill(fs, list.getFirst().floatValue());
        } else {
            for (int j = 0; j < list.size(); j++) {
                fs[j] = list.get(j);
            }
        }

        if (this.type.isIntStorage()) {
            this.setSafe((int)fs[0], (int)fs[1], (int)fs[2]);
        } else {
            this.set(Arrays.copyOfRange(fs, 0, i));
        }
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

    public Uniform.Type getType() {
        return this.type;
    }

    @Override
    public final void set(float f) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
    }

    @Override
    public final void set(float f, float g) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
    }

    @Override
    public final void set(float f, float g, float h) {
        this.floatValues.position(0);
        this.floatValues.put(0, f);
        this.floatValues.put(1, g);
        this.floatValues.put(2, h);
    }

    @Override
    public final void set(Vector3f vector3f) {
        this.floatValues.position(0);
        vector3f.get(this.floatValues);
    }

    @Override
    public final void set(float f, float g, float h, float i) {
        this.floatValues.position(0);
        this.floatValues.put(f);
        this.floatValues.put(g);
        this.floatValues.put(h);
        this.floatValues.put(i);
        this.floatValues.flip();
    }

    private void setSafe(int i, int j, int k) {
        this.intValues.position(0);
        if (this.type == Uniform.Type.INT || this.type == Uniform.Type.IVEC3) {
            this.intValues.put(0, i);
        }

        if (this.type == Uniform.Type.IVEC3) {
            this.intValues.put(1, j);
            this.intValues.put(2, k);
        }
    }

    @Override
    public final void set(int i) {
        this.intValues.position(0);
        this.intValues.put(0, i);
    }

    @Override
    public final void set(int i, int j, int k) {
        this.intValues.position(0);
        this.intValues.put(0, i);
        this.intValues.put(1, j);
        this.intValues.put(2, k);
    }

    @Override
    public final void set(float[] fs) {
        if (fs.length < this.type.count) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.type.count, fs.length);
        } else {
            this.floatValues.position(0);
            this.floatValues.put(fs);
            this.floatValues.position(0);
        }
    }

    @Override
    public final void set(Matrix4f matrix4f) {
        this.floatValues.position(0);
        matrix4f.get(this.floatValues);
    }

    public void upload() {
        if (this.type.isIntStorage()) {
            this.type.uploadIntBuffer(this.location, this.intValues);
        } else {
            this.type.uploadFloatBuffer(this.location, this.floatValues);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Type implements StringRepresentable {
        INT(1, "int"),
        IVEC3(3, "ivec3"),
        FLOAT(1, "float"),
        VEC2(2, "vec2"),
        VEC3(3, "vec3"),
        VEC4(4, "vec4"),
        MATRIX4X4(16, "matrix4x4");

        public static final StringRepresentable.EnumCodec<Uniform.Type> CODEC = StringRepresentable.fromEnum(Uniform.Type::values);
        final int count;
        final String name;

        Type(final int i, final String string) {
            this.count = i;
            this.name = string;
        }

        boolean isIntStorage() {
            return this == INT || this == IVEC3;
        }

        void uploadIntBuffer(int i, IntBuffer intBuffer) {
            switch (this) {
                case INT:
                    RenderSystem.glUniform1(i, intBuffer);
                    break;
                case IVEC3:
                    RenderSystem.glUniform3(i, intBuffer);
            }
        }

        void uploadFloatBuffer(int i, FloatBuffer floatBuffer) {
            switch (this) {
                case FLOAT:
                    RenderSystem.glUniform1(i, floatBuffer);
                    break;
                case VEC2:
                    RenderSystem.glUniform2(i, floatBuffer);
                    break;
                case VEC3:
                    RenderSystem.glUniform3(i, floatBuffer);
                    break;
                case VEC4:
                    RenderSystem.glUniform4(i, floatBuffer);
                    break;
                case MATRIX4X4:
                    RenderSystem.glUniformMatrix4(i, floatBuffer);
            }
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

