package net.minecraft.unmapped;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class C_51819416 {
    private final Vec3d f_88307566;
    private final float f_04077275;
    private final float f_20300763;

    public C_51819416(Vec3d vec3d, float f, float g) {
        this.f_88307566 = vec3d;
        this.f_04077275 = f;
        this.f_20300763 = g;
    }

    public Vec3d m_90456232() {
        return this.f_88307566;
    }

    public float m_41083670() {
        return this.f_04077275;
    }

    public float m_94525333() {
        return this.f_20300763;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_51819416 c_51819416 = (C_51819416)object;
            return Float.compare(c_51819416.f_04077275, this.f_04077275) == 0
                && Float.compare(c_51819416.f_20300763, this.f_20300763) == 0
                && Objects.equals(this.f_88307566, c_51819416.f_88307566);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_88307566, this.f_04077275, this.f_20300763);
    }

    @Override
    public String toString() {
        return "PosAndRot[" + this.f_88307566 + " (" + this.f_04077275 + ", " + this.f_20300763 + ")]";
    }
}

