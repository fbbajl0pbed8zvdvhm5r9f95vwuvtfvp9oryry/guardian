package net.minecraft.util.registry;

public class BiDefaultedRegistry extends SimpleRegistry {
    private final String field_8395;
    private Object defaultValue;

    public BiDefaultedRegistry(String var1) {
        this.field_8395 = var1;
    }

    @Override
    public void add(int var1, String var2, Object var3) {
        if (this.field_8395.equals(var2)) {
            this.defaultValue = var3;
        }

        super.add(var1, var2, var3);
    }

    @Override
    public Object get(String var1) {
        Object var2 = super.get(var1);
        return var2 == null ? this.defaultValue : var2;
    }

    @Override
    public Object getByRawId(int var1) {
        Object var2 = super.getByRawId(var1);
        return var2 == null ? this.defaultValue : var2;
    }
}

