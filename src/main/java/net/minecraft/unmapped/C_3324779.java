package net.minecraft.unmapped;

public abstract class C_3324779 {
    private int f_8217567;

    public static C_3324779 m_9581220(final C_3432227 c_3432227, final int i) {
        return new C_3324779() {
            @Override
            public int m_9095741() {
                return c_3432227.m_9543627(i);
            }

            @Override
            public void m_0562644(int ix) {
                c_3432227.m_4029398(i, i);
            }
        };
    }

    public static C_3324779 m_0391956(final int[] is, final int i) {
        return new C_3324779() {
            @Override
            public int m_9095741() {
                return is[i];
            }

            @Override
            public void m_0562644(int ix) {
                is[i] = i;
            }
        };
    }

    public static C_3324779 m_3730360() {
        return new C_3324779() {
            private int f_1127074;

            @Override
            public int m_9095741() {
                return this.f_1127074;
            }

            @Override
            public void m_0562644(int i) {
                this.f_1127074 = i;
            }
        };
    }

    public abstract int m_9095741();

    public abstract void m_0562644(int i);

    public boolean m_8223575() {
        int i = this.m_9095741();
        boolean bl = i != this.f_8217567;
        this.f_8217567 = i;
        return bl;
    }
}

