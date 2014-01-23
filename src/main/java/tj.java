import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class tj implements te {
    private final th a;
    private final td b;
    private final Map c = Maps.newHashMap();
    private final Map d = Maps.newHashMap();
    private final Map e = Maps.newHashMap();
    private double f;
    private boolean g = true;
    private double h;

    public tj(th var1, td var2) {
        this.a = var1;
        this.b = var2;
        this.f = var2.b();

        for (int var3 = 0; var3 < 3; var3++) {
            this.c.put(var3, Sets.newHashSet());
        }
    }

    @Override
    public td a() {
        return this.b;
    }

    @Override
    public double b() {
        return this.f;
    }

    @Override
    public void a(double var1) {
        if (var1 != this.b()) {
            this.f = var1;
            this.f();
        }
    }

    public Collection a(int var1) {
        return (Collection)this.c.get(var1);
    }

    @Override
    public Collection c() {
        HashSet var1 = Sets.newHashSet();

        for (int var2 = 0; var2 < 3; var2++) {
            var1.addAll(this.a(var2));
        }

        return var1;
    }

    @Override
    public tf a(UUID var1) {
        return (tf)this.e.get(var1);
    }

    @Override
    public void a(tf var1) {
        if (this.a(var1.a()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }

        Set var2 = (Set)this.d.get(var1.b());
        if (var2 == null) {
            var2 = Sets.newHashSet();
            this.d.put(var1.b(), var2);
        }

        ((Set)this.c.get(var1.c())).add(var1);
        var2.add(var1);
        this.e.put(var1.a(), var1);
        this.f();
    }

    private void f() {
        this.g = true;
        this.a.a(this);
    }

    @Override
    public void b(tf var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            Set var3 = (Set)this.c.get(var2);
            var3.remove(var1);
        }

        Set var4 = (Set)this.d.get(var1.b());
        if (var4 != null) {
            var4.remove(var1);
            if (var4.isEmpty()) {
                this.d.remove(var1.b());
            }
        }

        this.e.remove(var1.a());
        this.f();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void d() {
        Collection var1 = this.c();
        if (var1 != null) {
            for (tf var3 : Lists.newArrayList(var1)) {
                this.b(var3);
            }
        }
    }

    @Override
    public double e() {
        if (this.g) {
            this.h = this.g();
            this.g = false;
        }

        return this.h;
    }

    private double g() {
        double var1 = this.b();

        for (tf var4 : this.a(0)) {
            var1 += var4.d();
        }

        double var7 = var1;

        for (tf var6 : this.a(1)) {
            var7 += var1 * var6.d();
        }

        for (tf var9 : this.a(2)) {
            var7 *= 1.0 + var9.d();
        }

        return this.b.a(var7);
    }
}

