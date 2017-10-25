package net.minecraft.unmapped;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.math.Quaternion;
import net.minecraft.client.render.math.Vector3f;

@Environment(EnvType.CLIENT)
public class C_40247566 {
    private final float[] f_85539755;

    public C_40247566(C_40247566 c_40247566) {
        this.f_85539755 = Arrays.copyOf(c_40247566.f_85539755, 4);
    }

    public C_40247566() {
        this.f_85539755 = new float[4];
    }

    public C_40247566(float f, float g, float h, float i) {
        this.f_85539755 = new float[]{f, g, h, i};
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_40247566 c_40247566 = (C_40247566)object;
            return Arrays.equals(this.f_85539755, c_40247566.f_85539755);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.f_85539755);
    }

    public float m_13957956() {
        return this.f_85539755[0];
    }

    public float m_66172208() {
        return this.f_85539755[1];
    }

    public float m_82678253() {
        return this.f_85539755[2];
    }

    public float m_36196468() {
        return this.f_85539755[3];
    }

    public void m_84152655(Vector3f vector3f) {
        this.f_85539755[0] = this.f_85539755[0] * vector3f.x();
        this.f_85539755[1] = this.f_85539755[1] * vector3f.y();
        this.f_85539755[2] = this.f_85539755[2] * vector3f.z();
    }

    public void m_40030166(float f, float g, float h, float i) {
        this.f_85539755[0] = f;
        this.f_85539755[1] = g;
        this.f_85539755[2] = h;
        this.f_85539755[3] = i;
    }

    public void m_23248466(Matrix4f matrix4f) {
        float[] fs = Arrays.copyOf(this.f_85539755, 4);

        for (int i = 0; i < 4; i++) {
            this.f_85539755[i] = 0.0F;

            for (int j = 0; j < 4; j++) {
                this.f_85539755[i] = this.f_85539755[i] + matrix4f.get(i, j) * fs[j];
            }
        }
    }

    public void m_48283536(Quaternion quaternion) {
        Quaternion quaternion2 = new Quaternion(quaternion);
        quaternion2.mul(new Quaternion(this.m_13957956(), this.m_66172208(), this.m_82678253(), 0.0F));
        Quaternion quaternion3 = new Quaternion(quaternion);
        quaternion3.conj();
        quaternion2.mul(quaternion3);
        this.m_40030166(quaternion2.i(), quaternion2.j(), quaternion2.k(), this.m_36196468());
    }
}

