package net.minecraft.util.registry;

public class DefaultedIdRegistry extends IdRegistry {
    private final String defaultKey;
    private Object defaultValue;

    public DefaultedIdRegistry(String var1) {
        this.defaultKey = var1;
    }

    @Override
    public void register(int var1, String var2, Object var3) {
        if (this.defaultKey.equals(var2)) {
            this.defaultValue = var3;
        }

        super.register(var1, var2, var3);
    }

    @Override
    public Object get(String var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }

    @Override
    public Object get(int var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }
}

