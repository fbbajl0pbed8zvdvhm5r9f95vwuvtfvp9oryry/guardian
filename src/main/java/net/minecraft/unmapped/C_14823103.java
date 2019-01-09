package net.minecraft.unmapped;

public class C_14823103 implements C_45135695 {
    private final int[] f_54357942;

    public C_14823103(int i) {
        this.f_54357942 = new int[i];
    }

    @Override
    public int m_23397347(int i) {
        return this.f_54357942[i];
    }

    @Override
    public void m_16345298(int i, int j) {
        this.f_54357942[i] = j;
    }

    @Override
    public int m_76505058() {
        return this.f_54357942.length;
    }
}

