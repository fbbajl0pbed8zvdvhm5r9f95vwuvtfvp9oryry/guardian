package net.minecraft.util;

public abstract class Lazy {
    private Object value;
    private boolean initialized = false;

    public Object get() {
        if (!this.initialized) {
            this.initialized = true;
            this.value = this.create();
        }

        return this.value;
    }

    protected abstract Object create();
}

