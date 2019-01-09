package net.minecraft.unmapped;

public abstract class C_92821142 {
    private int f_77337321;

    public static C_92821142 m_68177139(final C_45135695 c_45135695, final int i) {
        return new C_92821142() {
            @Override
            public int m_76634887() {
                return c_45135695.m_23397347(i);
            }

            @Override
            public void m_59284026(int ix) {
                c_45135695.m_16345298(i, i);
            }
        };
    }

    public static C_92821142 m_20466237(final int[] is, final int i) {
        return new C_92821142() {
            @Override
            public int m_76634887() {
                return is[i];
            }

            @Override
            public void m_59284026(int ix) {
                is[i] = i;
            }
        };
    }

    public static C_92821142 m_42940294() {
        return new C_92821142() {
            private int f_97409980;

            @Override
            public int m_76634887() {
                return this.f_97409980;
            }

            @Override
            public void m_59284026(int i) {
                this.f_97409980 = i;
            }
        };
    }

    public abstract int m_76634887();

    public abstract void m_59284026(int i);

    public boolean m_32215906() {
        int i = this.m_76634887();
        boolean bl = i != this.f_77337321;
        this.f_77337321 = i;
        return bl;
    }
}

