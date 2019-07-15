package net.minecraft.unmapped;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class C_0521206 {
    private final Vec3d f_9364283;
    private final float f_1781577;
    private final float f_0772653;

    public C_0521206(Vec3d vec3d, float f, float g) {
        this.f_9364283 = vec3d;
        this.f_1781577 = f;
        this.f_0772653 = g;
    }

    public Vec3d m_9378474() {
        return this.f_9364283;
    }

    public float m_4122444() {
        return this.f_1781577;
    }

    public float m_1237011() {
        return this.f_0772653;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_0521206 c_0521206 = (C_0521206)object;
            return Float.compare(c_0521206.f_1781577, this.f_1781577) == 0
                && Float.compare(c_0521206.f_0772653, this.f_0772653) == 0
                && Objects.equals(this.f_9364283, c_0521206.f_9364283);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_9364283, this.f_1781577, this.f_0772653);
    }

    @Override
    public String toString() {
        return "PosAndRot[" + this.f_9364283 + " (" + this.f_1781577 + ", " + this.f_0772653 + ")]";
    }
}

