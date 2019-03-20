package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.openal.AL10;

@Environment(EnvType.CLIENT)
public class C_74689257 {
    public static final Vec3d f_17531044 = new Vec3d(0.0, 1.0, 0.0);
    private float f_56959741 = 1.0F;

    public void m_10630834(Vec3d vec3d) {
        AL10.alListener3f(4100, (float)vec3d.x, (float)vec3d.y, (float)vec3d.z);
    }

    public void m_85064321(Vec3d vec3d, Vec3d vec3d2) {
        AL10.alListenerfv(4111, new float[]{(float)vec3d.x, (float)vec3d.y, (float)vec3d.z, (float)vec3d2.x, (float)vec3d2.y, (float)vec3d2.z});
    }

    public void m_15687448(float f) {
        AL10.alListenerf(4106, f);
        this.f_56959741 = f;
    }

    public float m_73041130() {
        return this.f_56959741;
    }

    public void m_64213465() {
        this.m_10630834(Vec3d.ZERO);
        this.m_85064321(new Vec3d(0.0, 0.0, -1.0), f_17531044);
    }
}

