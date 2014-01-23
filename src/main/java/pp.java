import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class pp implements Map {
    private final Map a = Maps.newLinkedHashMap();

    @Override
    public int size() {
        return this.a.size();
    }

    @Override
    public boolean isEmpty() {
        return this.a.isEmpty();
    }

    @Override
    public boolean containsKey(Object var1) {
        return this.a.containsKey(var1.toString().toLowerCase());
    }

    @Override
    public boolean containsValue(Object var1) {
        return this.a.containsKey(var1);
    }

    @Override
    public Object get(Object var1) {
        return this.a.get(var1.toString().toLowerCase());
    }

    public Object a(String var1, Object var2) {
        return this.a.put(var1.toLowerCase(), var2);
    }

    @Override
    public Object remove(Object var1) {
        return this.a.remove(var1.toString().toLowerCase());
    }

    @Override
    public void putAll(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            this.a((String)var3.getKey(), var3.getValue());
        }
    }

    @Override
    public void clear() {
        this.a.clear();
    }

    @Override
    public Set keySet() {
        return this.a.keySet();
    }

    @Override
    public Collection values() {
        return this.a.values();
    }

    @Override
    public Set entrySet() {
        return this.a.entrySet();
    }
}

