package net.minecraft.util.registry;

import org.apache.commons.lang3.Validate;

public class BiDefaultedRegistry extends SimpleRegistry {
    private final Object defaultKey;
    private Object defaultValue;

    public BiDefaultedRegistry(Object var1) {
        this.defaultKey = var1;
    }

    @Override
    public void add(int var1, Object var2, Object var3) {
        if (this.defaultKey.equals(var2)) {
            this.defaultValue = var3;
        }

        super.add(var1, var2, var3);
    }

    public void validateDefaultKey() {
        Validate.notNull(this.defaultKey);
    }

    @Override
    public Object get(Object var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }

    @Override
    public Object getByRawId(int var1) {
        Object var2 = super.getByRawId(var1);
        return var2 == null ? this.defaultValue : var2;
    }
}

