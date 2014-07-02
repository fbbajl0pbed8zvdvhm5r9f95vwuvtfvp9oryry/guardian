package net.minecraft.util.registry;

import org.apache.commons.lang3.Validate;

public class DefaultedIdRegistry extends IdRegistry {
    private final Object defaultKey;
    private Object defaultValue;

    public DefaultedIdRegistry(Object var1) {
        this.defaultKey = var1;
    }

    @Override
    public void register(int var1, Object var2, Object var3) {
        if (this.defaultKey.equals(var2)) {
            this.defaultValue = var3;
        }

        super.register(var1, var2, var3);
    }

    public void validate() {
        Validate.notNull(this.defaultKey);
    }

    @Override
    public Object get(Object var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }

    @Override
    public Object get(int var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }
}

