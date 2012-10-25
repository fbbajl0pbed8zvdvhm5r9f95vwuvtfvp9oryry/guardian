package net.minecraft.util.registry;

public class DefaultedRegistry extends MutableRegistry {
    private final Object defaultValue;

    public DefaultedRegistry(Object var1) {
        this.defaultValue = var1;
    }

    @Override
    public Object get(Object var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }
}

