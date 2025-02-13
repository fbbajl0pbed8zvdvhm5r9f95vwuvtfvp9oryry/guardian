package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringIdentifiable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/**
 * Represents a uniform variable.
 * 
 * @see <a href="https://www.khronos.org/opengl/wiki/Uniform_(GLSL)">
 * Uniform (GLSL) - OpenGL Wiki</a>
 */
@Environment(EnvType.CLIENT)
public class GlUniform extends Uniform implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private int location;
    private final GlUniform.UniformType type;
    private final IntBuffer intData;
    private final FloatBuffer floatData;
    private final String name;

    public GlUniform(String name, GlUniform.UniformType type) {
        this.name = name;
        this.type = type;
        if (type.isIntegerData()) {
            this.intData = MemoryUtil.memAllocInt(type.size);
            this.floatData = null;
        } else {
            this.intData = null;
            this.floatData = MemoryUtil.memAllocFloat(type.size);
        }

        this.location = -1;
    }

    public static int getUniformLocation(int program, CharSequence name) {
        return GlStateManager._glGetUniformLocation(program, name);
    }

    public static void uniform1(int location, int value) {
        RenderSystem.glUniform1i(location, value);
    }

    public void set(List<Float> values, int count) {
        float[] fs = new float[Math.max(count, 16)];
        if (values.size() == 1) {
            Arrays.fill(fs, values.getFirst().floatValue());
        } else {
            for (int i = 0; i < values.size(); i++) {
                fs[i] = values.get(i);
            }
        }

        if (this.type.isIntegerData()) {
            this.uploadIntOrIVecData((int)fs[0], (int)fs[1], (int)fs[2]);
        } else {
            this.set(Arrays.copyOfRange(fs, 0, count));
        }
    }

    @Override
    public void close() {
        if (this.intData != null) {
            MemoryUtil.memFree(this.intData);
        }

        if (this.floatData != null) {
            MemoryUtil.memFree(this.floatData);
        }
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public String getName() {
        return this.name;
    }

    public GlUniform.UniformType getDataType() {
        return this.type;
    }

    @Override
    public final void set(float value1) {
        this.floatData.position(0);
        this.floatData.put(0, value1);
    }

    @Override
    public final void set(float value1, float value2) {
        this.floatData.position(0);
        this.floatData.put(0, value1);
        this.floatData.put(1, value2);
    }

    @Override
    public final void set(float value1, float value2, float value3) {
        this.floatData.position(0);
        this.floatData.put(0, value1);
        this.floatData.put(1, value2);
        this.floatData.put(2, value3);
    }

    @Override
    public final void set(Vector3f vector) {
        this.floatData.position(0);
        vector.get(this.floatData);
    }

    @Override
    public final void setAndFlip(float value1, float value2, float value3, float value4) {
        this.floatData.position(0);
        this.floatData.put(value1);
        this.floatData.put(value2);
        this.floatData.put(value3);
        this.floatData.put(value4);
        this.floatData.flip();
    }

    private void uploadIntOrIVecData(int x, int y, int z) {
        this.intData.position(0);
        if (this.type == GlUniform.UniformType.INT || this.type == GlUniform.UniformType.IVEC3) {
            this.intData.put(0, x);
        }

        if (this.type == GlUniform.UniformType.IVEC3) {
            this.intData.put(1, y);
            this.intData.put(2, z);
        }
    }

    @Override
    public final void set(int value) {
        this.intData.position(0);
        this.intData.put(0, value);
    }

    @Override
    public final void set(int value1, int value2, int value3) {
        this.intData.position(0);
        this.intData.put(0, value1);
        this.intData.put(1, value2);
        this.intData.put(2, value3);
    }

    @Override
    public final void set(float[] values) {
        if (values.length < this.type.size) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.type.size, values.length);
        } else {
            this.floatData.position(0);
            this.floatData.put(values);
            this.floatData.position(0);
        }
    }

    @Override
    public final void set(Matrix4f values) {
        this.floatData.position(0);
        values.get(this.floatData);
    }

    public void upload() {
        if (this.type.isIntegerData()) {
            this.type.uploadIntData(this.location, this.intData);
        } else {
            this.type.uploadFloatData(this.location, this.floatData);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum UniformType implements StringIdentifiable {
        INT(1, "int"),
        IVEC3(3, "ivec3"),
        FLOAT(1, "float"),
        VEC2(2, "vec2"),
        VEC3(3, "vec3"),
        VEC4(4, "vec4"),
        MATRIX4X4(16, "matrix4x4");

        public static final StringIdentifiable.EnumCodec<GlUniform.UniformType> CODEC = StringIdentifiable.createCodec(GlUniform.UniformType::values);
        final int size;
        final String name;

        UniformType(final int size, final String name) {
            this.size = size;
            this.name = name;
        }

        boolean isIntegerData() {
            return this == INT || this == IVEC3;
        }

        void uploadIntData(int location, IntBuffer buffer) {
            switch (this) {
                case INT:
                    RenderSystem.glUniform1(location, buffer);
                    break;
                case IVEC3:
                    RenderSystem.glUniform3(location, buffer);
            }
        }

        void uploadFloatData(int location, FloatBuffer buffer) {
            switch (this) {
                case FLOAT:
                    RenderSystem.glUniform1(location, buffer);
                    break;
                case VEC2:
                    RenderSystem.glUniform2(location, buffer);
                    break;
                case VEC3:
                    RenderSystem.glUniform3(location, buffer);
                    break;
                case VEC4:
                    RenderSystem.glUniform4(location, buffer);
                    break;
                case MATRIX4X4:
                    RenderSystem.glUniformMatrix4(location, buffer);
            }
        }

        @Override
        public String asString() {
            return this.name;
        }
    }
}

