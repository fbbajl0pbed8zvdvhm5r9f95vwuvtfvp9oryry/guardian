package net.minecraft.util;

import gnu.trove.map.hash.TIntIntHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CrudeIncrementalIntIdentityHashMap {
    private TIntIntHashMap ids = new TIntIntHashMap(256, 0.5F, -1, -1);
    private List values = new ArrayList();

    public void put(Object var1, int var2) {
        this.ids.put(System.identityHashCode(var1), var2);
        if (var2 >= this.values.size()) {
            while (this.values.size() <= var2) {
                this.values.add(null);
            }
        }

        this.values.set(var2, var1);
    }

    public int getId(Object var1) {
        return this.ids.get(System.identityHashCode(var1));
    }

    public Object get(int var1) {
        return var1 > 0 && var1 < this.values.size() ? this.values.get(var1) : null;
    }

    public List values() {
        return Collections.unmodifiableList(this.values);
    }
}

