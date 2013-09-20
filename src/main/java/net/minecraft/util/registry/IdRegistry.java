package net.minecraft.util.registry;

import java.util.Iterator;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.IdObjectIterable;

public class IdRegistry extends MappedRegistry implements IdObjectIterable {
    private final CrudeIncrementalIntIdentityHashMap ids = new CrudeIncrementalIntIdentityHashMap();

    public void register(int var1, String var2, Object var3) {
        this.ids.put(var3, var1);
        this.put(this.validateKey(var2), var3);
    }

    private String validateKey(String var1) {
        return var1.indexOf(58) == -1 ? "minecraft:" + var1 : var1;
    }

    public Object get(String var1) {
        return super.get(this.validateKey(var1));
    }

    public boolean containsKey(String var1) {
        return super.containsKey(this.validateKey(var1));
    }

    public int getId(Object var1) {
        return this.ids.getId(var1);
    }

    public Object get(int var1) {
        return this.ids.get(var1);
    }

    @Override
    public Iterator iterator() {
        return this.ids.iterator();
    }
}

