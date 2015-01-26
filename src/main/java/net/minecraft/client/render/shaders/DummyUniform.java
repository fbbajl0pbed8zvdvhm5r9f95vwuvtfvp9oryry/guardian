package net.minecraft.client.render.shaders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class DummyUniform extends Uniform {
    public DummyUniform() {
        super("dummy", 4, 1, null);
    }

    @Override
    public void set(float f) {
    }

    @Override
    public void set(float f, float g) {
    }

    @Override
    public void set(float f, float g, float h) {
    }

    @Override
    public void set(float f, float g, float h, float i) {
    }

    @Override
    public void setSafe(float f, float g, float h, float i) {
    }

    @Override
    public void setSafe(int i, int j, int k, int l) {
    }

    @Override
    public void set(float[] fs) {
    }

    @Override
    public void set(
        float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, float r, float s, float t, float u
    ) {
    }

    @Override
    public void set(Matrix4f matrix4f) {
    }
}

