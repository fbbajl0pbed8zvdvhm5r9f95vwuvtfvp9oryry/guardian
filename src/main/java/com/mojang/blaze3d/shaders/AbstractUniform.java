package com.mojang.blaze3d.shaders;

import com.mojang.math.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AbstractUniform {
    public void set(float x) {
    }

    public void set(float x, float y) {
    }

    public void set(float x, float y, float z) {
    }

    public void set(float x, float y, float z, float w) {
    }

    public void setSafe(float x, float y, float z, float w) {
    }

    public void setSafe(int x, int y, int z, int w) {
    }

    public void set(float[] valueArray) {
    }

    public void set(Matrix4f matrix) {
    }
}

