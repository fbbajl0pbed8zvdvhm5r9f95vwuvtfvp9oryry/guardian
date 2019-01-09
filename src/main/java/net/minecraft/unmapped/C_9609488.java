package net.minecraft.unmapped;

public class C_9609488 implements C_3432227 {
    private final int[] f_6159504;

    public C_9609488(int i) {
        this.f_6159504 = new int[i];
    }

    @Override
    public int m_9543627(int i) {
        return this.f_6159504[i];
    }

    @Override
    public void m_4029398(int i, int j) {
        this.f_6159504[i] = j;
    }

    @Override
    public int m_7275924() {
        return this.f_6159504.length;
    }
}

