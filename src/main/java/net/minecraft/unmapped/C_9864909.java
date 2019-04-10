package net.minecraft.unmapped;

public class C_9864909 {
    public final float f_1239645;
    public final float f_2243091;
    public final boolean f_3529218;

    public C_9864909(float f, float g, boolean bl) {
        this.f_1239645 = f;
        this.f_2243091 = g;
        this.f_3529218 = bl;
    }

    public C_9864909 m_5423039(float f) {
        return this.m_8867855(f, f);
    }

    public C_9864909 m_8867855(float f, float g) {
        return !this.f_3529218 && (f != 1.0F || g != 1.0F) ? m_5297796(this.f_1239645 * f, this.f_2243091 * g) : this;
    }

    public static C_9864909 m_5297796(float f, float g) {
        return new C_9864909(f, g, false);
    }

    public static C_9864909 m_7362519(float f, float g) {
        return new C_9864909(f, g, true);
    }

    @Override
    public String toString() {
        return "EntityDimensions w=" + this.f_1239645 + ", h=" + this.f_2243091 + ", fixed=" + this.f_3529218;
    }
}

