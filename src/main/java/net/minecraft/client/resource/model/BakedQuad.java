package net.minecraft.client.resource.model;

import javax.vecmath.AxisAngle4d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.FaceBakery;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedQuad {
    private final BakedElement element;
    private int[] vertices;

    public BakedQuad(BakedElement var1) {
        this.element = var1;
        this.vertices = FaceBakery.computeVertices(var1);
    }

    public BakedQuad rotate(Vector3d var1, Matrix4d var2, Vector3d var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            this.m_51337530(var4, var1, var2, var3);
        }

        return this;
    }

    private void m_51337530(int var1, Vector3d var2, Matrix4d var3, Vector3d var4) {
        int var5 = 7 * var1;
        Vector3d var6 = new Vector3d(
            Float.intBitsToFloat(this.vertices[var5]), Float.intBitsToFloat(this.vertices[var5 + 1]), Float.intBitsToFloat(this.vertices[var5 + 2])
        );
        var6.sub(var2);
        var3.transform(var6);
        var6.x = var6.x * var4.x;
        var6.y = var6.y * var4.y;
        var6.z = var6.z * var4.z;
        var6.add(var2);
        this.vertices[var5] = Float.floatToRawIntBits((float)var6.x);
        this.vertices[var5 + 1] = Float.floatToRawIntBits((float)var6.y);
        this.vertices[var5 + 2] = Float.floatToRawIntBits((float)var6.z);
    }

    public BakedQuad m_72477883(Vector3d var1, Vector3d var2, Vector3d var3) {
        Matrix4d var4 = this.m_15937439();
        if (var2.x != 0.0) {
            var4.mul(this.m_58068409(new AxisAngle4d(1.0, 0.0, 0.0, var2.x * (Math.PI / 180.0))));
        }

        if (var2.y != 0.0) {
            var4.mul(this.m_58068409(new AxisAngle4d(0.0, 1.0, 0.0, var2.y * (Math.PI / 180.0))));
        }

        if (var2.z != 0.0) {
            var4.mul(this.m_58068409(new AxisAngle4d(0.0, 0.0, 1.0, var2.z * (Math.PI / 180.0))));
        }

        return this.rotate(var1, var4, var3);
    }

    protected Matrix4d m_58068409(AxisAngle4d var1) {
        Matrix4d var2 = this.m_15937439();
        var2.setRotation(var1);
        return var2;
    }

    protected Matrix4d m_15937439() {
        Matrix4d var1 = new Matrix4d();
        var1.setIdentity();
        return var1;
    }

    public final int[] getVertices() {
        return this.vertices;
    }

    public final Direction getNormal() {
        return this.element.getNormal();
    }

    public final Direction getFace() {
        return this.element.getFace();
    }

    public boolean hasTint() {
        return this.element.hasTint();
    }

    public boolean isOverlay() {
        return this.element.isOverlay();
    }
}

