import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

public abstract class th {
    protected final Map a = Maps.newHashMap();
    protected final Map b = new pp();

    public te a(td var1) {
        return (te)this.a.get(var1);
    }

    public te a(String var1) {
        return (te)this.b.get(var1);
    }

    public abstract te b(td var1);

    public Collection a() {
        return this.b.values();
    }

    public void a(tj var1) {
    }

    public void a(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            te var4 = this.a((String)var3.getKey());
            if (var4 != null) {
                var4.b((tf)var3.getValue());
            }
        }
    }

    public void b(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            te var4 = this.a((String)var3.getKey());
            if (var4 != null) {
                var4.b((tf)var3.getValue());
                var4.a((tf)var3.getValue());
            }
        }
    }
}

