package net.minecraft.unmapped;

public class C_1862863 implements Runnable {
    private final int f_9757330;
    private final Runnable f_0012059;

    public C_1862863(int i, Runnable runnable) {
        this.f_9757330 = i;
        this.f_0012059 = runnable;
    }

    public int m_2775359() {
        return this.f_9757330;
    }

    @Override
    public void run() {
        this.f_0012059.run();
    }
}

