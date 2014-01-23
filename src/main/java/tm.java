import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class tm extends th {
    private final Set d = Sets.newHashSet();
    protected final Map c = new pp();

    public tj c(td var1) {
        return (tj)super.a(var1);
    }

    public tj b(String var1) {
        te var2 = super.a(var1);
        if (var2 == null) {
            var2 = (te)this.c.get(var1);
        }

        return (tj)var2;
    }

    @Override
    public te b(td var1) {
        if (this.b.containsKey(var1.a())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        tj var2 = new tj(this, var1);
        this.b.put(var1.a(), var2);
        if (var1 instanceof tk && ((tk)var1).f() != null) {
            this.c.put(((tk)var1).f(), var2);
        }

        this.a.put(var1, var2);
        return var2;
    }

    @Override
    public void a(tj var1) {
        if (var1.a().c()) {
            this.d.add(var1);
        }
    }

    public Set b() {
        return this.d;
    }

    public Collection c() {
        HashSet var1 = Sets.newHashSet();

        for (te var3 : this.a()) {
            if (var3.a().c()) {
                var1.add(var3);
            }
        }

        return var1;
    }
}

