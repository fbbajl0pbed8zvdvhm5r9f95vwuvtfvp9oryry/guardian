package net.minecraft.unmapped;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.math.Quaternion;
import net.minecraft.client.render.math.Vector3f;

@Environment(EnvType.CLIENT)
public class C_2900924 {
    private final float[] f_7400070;

    public C_2900924(C_2900924 c_2900924) {
        this.f_7400070 = Arrays.copyOf(c_2900924.f_7400070, 4);
    }

    public C_2900924() {
        this.f_7400070 = new float[4];
    }

    public C_2900924(float f, float g, float h, float i) {
        this.f_7400070 = new float[]{f, g, h, i};
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_2900924 c_2900924 = (C_2900924)object;
            return Arrays.equals(this.f_7400070, c_2900924.f_7400070);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.f_7400070);
    }

    public float m_0936437() {
        return this.f_7400070[0];
    }

    public float m_9666722() {
        return this.f_7400070[1];
    }

    public float m_7463057() {
        return this.f_7400070[2];
    }

    public float m_4570389() {
        return this.f_7400070[3];
    }

    public void m_4737719(Vector3f vector3f) {
        this.f_7400070[0] = this.f_7400070[0] * vector3f.x();
        this.f_7400070[1] = this.f_7400070[1] * vector3f.y();
        this.f_7400070[2] = this.f_7400070[2] * vector3f.z();
    }

    public void m_5518018(float f, float g, float h, float i) {
        this.f_7400070[0] = f;
        this.f_7400070[1] = g;
        this.f_7400070[2] = h;
        this.f_7400070[3] = i;
    }

    public void m_7878928(Matrix4f matrix4f) {
        float[] fs = Arrays.copyOf(this.f_7400070, 4);

        for (int i = 0; i < 4; i++) {
            this.f_7400070[i] = 0.0F;

            for (int j = 0; j < 4; j++) {
                this.f_7400070[i] = this.f_7400070[i] + matrix4f.get(i, j) * fs[j];
            }
        }
    }

    public void m_9657057(Quaternion quaternion) {
        Quaternion quaternion2 = new Quaternion(quaternion);
        quaternion2.mul(new Quaternion(this.m_0936437(), this.m_9666722(), this.m_7463057(), 0.0F));
        Quaternion quaternion3 = new Quaternion(quaternion);
        quaternion3.conj();
        quaternion2.mul(quaternion3);
        this.m_5518018(quaternion2.i(), quaternion2.j(), quaternion2.k(), this.m_4570389());
    }
}

