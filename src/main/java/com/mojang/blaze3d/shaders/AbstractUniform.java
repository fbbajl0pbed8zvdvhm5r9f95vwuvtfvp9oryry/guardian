package com.mojang.blaze3d.shaders;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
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

    public void set(int x) {
    }

    public void set(int x, int y) {
    }

    public void set(int x, int y, int z) {
    }

    public void set(int x, int y, int z, int w) {
    }

    public void set(float[] valueArray) {
    }

    public void set(Vector3f vector) {
    }

    public void set(Vector4f vector) {
    }

    public void setMat2x2(float x, float y, float z, float w) {
    }

    public void setMat2x3(float x, float y, float z, float w, float f, float g) {
    }

    public void setMat2x4(float f, float g, float h, float i, float j, float k, float l, float m) {
    }

    public void setMat3x2(float f, float g, float h, float i, float j, float k) {
    }

    public void setMat3x3(float f, float g, float h, float i, float j, float k, float l, float m, float n) {
    }

    public void setMat3x4(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q) {
    }

    public void setMat4x2(float f, float g, float h, float i, float j, float k, float l, float m) {
    }

    public void setMat4x3(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q) {
    }

    public void setMat4x4(
        float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, float r, float s, float t, float u
    ) {
    }

    public void set(Matrix4f matrix) {
    }
}

