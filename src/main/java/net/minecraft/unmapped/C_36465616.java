package net.minecraft.unmapped;

public class C_36465616 implements Runnable {
    private final int f_69756043;
    private final Runnable f_84546302;

    public C_36465616(int i, Runnable runnable) {
        this.f_69756043 = i;
        this.f_84546302 = runnable;
    }

    public int m_54948933() {
        return this.f_69756043;
    }

    @Override
    public void run() {
        this.f_84546302.run();
    }
}

