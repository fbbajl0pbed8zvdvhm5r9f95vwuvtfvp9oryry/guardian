package net.minecraft.unmapped;

public class C_40419101 {
    public final float f_94317505;
    public final float f_84971353;
    public final boolean f_35579017;

    public C_40419101(float f, float g, boolean bl) {
        this.f_94317505 = f;
        this.f_84971353 = g;
        this.f_35579017 = bl;
    }

    public C_40419101 m_49182340(float f) {
        return this.m_38969798(f, f);
    }

    public C_40419101 m_38969798(float f, float g) {
        return !this.f_35579017 && (f != 1.0F || g != 1.0F) ? m_68431019(this.f_94317505 * f, this.f_84971353 * g) : this;
    }

    public static C_40419101 m_68431019(float f, float g) {
        return new C_40419101(f, g, false);
    }

    public static C_40419101 m_41022179(float f, float g) {
        return new C_40419101(f, g, true);
    }

    @Override
    public String toString() {
        return "EntityDimensions w=" + this.f_94317505 + ", h=" + this.f_84971353 + ", fixed=" + this.f_35579017;
    }
}

