package net.minecraft.unmapped;

import net.minecraft.util.BlockableEventLoop;

public abstract class C_08114195<R extends Runnable> extends BlockableEventLoop<R> {
    private int f_20157672 = 0;

    public C_08114195(String string) {
        super(string);
    }

    @Override
    protected boolean shouldScheduleTasks() {
        return this.m_59088784() || super.shouldScheduleTasks();
    }

    protected boolean m_59088784() {
        return this.f_20157672 != 0;
    }

    @Override
    protected void runTask(R runnable) {
        this.f_20157672++;

        try {
            super.runTask(runnable);
        } finally {
            this.f_20157672--;
        }
    }
}

