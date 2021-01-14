package net.minecraft.client.renderer.culling;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class Frustum {
    private final Vector4f[] frustumData = new Vector4f[6];
    private double camX;
    private double camY;
    private double camZ;

    public Frustum(Matrix4f matrix4f, Matrix4f matrix4f2) {
        this.calculateFrustum(matrix4f, matrix4f2);
    }

    public void prepare(double camX, double camY, double camZ) {
        this.camX = camX;
        this.camY = camY;
        this.camZ = camZ;
    }

    private void calculateFrustum(Matrix4f projection, Matrix4f frustrumMatrix) {
        Matrix4f matrix4f = frustrumMatrix.copy();
        matrix4f.multiply(projection);
        matrix4f.transpose();
        this.getPlane(matrix4f, -1, 0, 0, 0);
        this.getPlane(matrix4f, 1, 0, 0, 1);
        this.getPlane(matrix4f, 0, -1, 0, 2);
        this.getPlane(matrix4f, 0, 1, 0, 3);
        this.getPlane(matrix4f, 0, 0, -1, 4);
        this.getPlane(matrix4f, 0, 0, 1, 5);
    }

    private void getPlane(Matrix4f frustrumMatrix, int x, int y, int z, int id) {
        Vector4f vector4f = new Vector4f(x, y, z, 1.0F);
        vector4f.transform(frustrumMatrix);
        vector4f.normalize();
        this.frustumData[id] = vector4f;
    }

    public boolean isVisible(AABB aabb) {
        return this.cubeInFrustum(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
    }

    private boolean cubeInFrustum(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        float f = (float)(minX - this.camX);
        float g = (float)(minY - this.camY);
        float h = (float)(minZ - this.camZ);
        float i = (float)(maxX - this.camX);
        float j = (float)(maxY - this.camY);
        float k = (float)(maxZ - this.camZ);
        return this.cubeInFrustum(f, g, h, i, j, k);
    }

    private boolean cubeInFrustum(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        for (int i = 0; i < 6; i++) {
            Vector4f vector4f = this.frustumData[i];
            if (!(vector4f.dot(new Vector4f(minX, minY, minZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(maxX, minY, minZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(minX, maxY, minZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(maxX, maxY, minZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(minX, minY, maxZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(maxX, minY, maxZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(minX, maxY, maxZ, 1.0F)) > 0.0F)
                && !(vector4f.dot(new Vector4f(maxX, maxY, maxZ, 1.0F)) > 0.0F)) {
                return false;
            }
        }

        return true;
    }
}

