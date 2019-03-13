package net.minecraft.unmapped;

import net.minecraft.util.BlockableEventLoop;

public abstract class C_5668133<R extends Runnable> extends BlockableEventLoop<R> {
    private int f_6706058 = 0;

    public C_5668133(String string) {
        super(string);
    }

    @Override
    protected boolean shouldScheduleTasks() {
        return this.m_3731595() || super.shouldScheduleTasks();
    }

    protected boolean m_3731595() {
        return this.f_6706058 != 0;
    }

    @Override
    protected void runTask(R runnable) {
        this.f_6706058++;

        try {
            super.runTask(runnable);
        } finally {
            this.f_6706058--;
        }
    }
}

