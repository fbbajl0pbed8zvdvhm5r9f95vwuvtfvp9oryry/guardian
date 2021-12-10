package net.minecraft.client.renderer.culling;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class Frustum {
    public static final int OFFSET_STEP = 4;
    private final Vector4f[] frustumData = new Vector4f[6];
    private Vector4f viewVector;
    private double camX;
    private double camY;
    private double camZ;

    public Frustum(Matrix4f matrix4f, Matrix4f matrix4f2) {
        this.calculateFrustum(matrix4f, matrix4f2);
    }

    public Frustum(Frustum frustum) {
        System.arraycopy(frustum.frustumData, 0, this.frustumData, 0, frustum.frustumData.length);
        this.camX = frustum.camX;
        this.camY = frustum.camY;
        this.camZ = frustum.camZ;
        this.viewVector = frustum.viewVector;
    }

    public Frustum offsetToFullyIncludeCameraCube(int i) {
        double d = Math.floor(this.camX / i) * i;
        double e = Math.floor(this.camY / i) * i;
        double f = Math.floor(this.camZ / i) * i;
        double g = Math.ceil(this.camX / i) * i;
        double h = Math.ceil(this.camY / i) * i;

        for (double j = Math.ceil(this.camZ / i) * i;
            !this.cubeCompletelyInFrustum(
                (float)(d - this.camX), (float)(e - this.camY), (float)(f - this.camZ), (float)(g - this.camX), (float)(h - this.camY), (float)(j - this.camZ)
            );
            this.camZ = this.camZ - this.viewVector.z() * 4.0F
        ) {
            this.camX = this.camX - this.viewVector.x() * 4.0F;
            this.camY = this.camY - this.viewVector.y() * 4.0F;
        }

        return this;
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
        this.viewVector = new Vector4f(0.0F, 0.0F, 1.0F, 0.0F);
        this.viewVector.transform(matrix4f);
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

    private boolean cubeCompletelyInFrustum(float f, float g, float h, float i, float j, float k) {
        for (int l = 0; l < 6; l++) {
            Vector4f vector4f = this.frustumData[l];
            if (vector4f.dot(new Vector4f(f, g, h, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(i, g, h, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(f, j, h, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(i, j, h, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(f, g, k, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(i, g, k, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(f, j, k, 1.0F)) <= 0.0F) {
                return false;
            }

            if (vector4f.dot(new Vector4f(i, j, k, 1.0F)) <= 0.0F) {
                return false;
            }
        }

        return true;
    }
}

