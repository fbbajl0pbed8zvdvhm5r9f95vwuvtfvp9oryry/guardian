import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class bbm {
    private final Map a = Maps.newHashMap();
    private final Map b = Maps.newHashMap();
    private final Map c = Maps.newHashMap();
    private final bbh[] d = new bbh[3];
    private final Map e = Maps.newHashMap();
    private final Map f = Maps.newHashMap();

    public bbh b(String var1) {
        return (bbh)this.a.get(var1);
    }

    public bbh a(String var1, bbr var2) {
        bbh var3 = this.b(var1);
        if (var3 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
        }

        var3 = new bbh(this, var1, var2);
        List var4 = (List)this.b.get(var2);
        if (var4 == null) {
            var4 = Lists.newArrayList();
            this.b.put(var2, var4);
        }

        var4.add(var3);
        this.a.put(var1, var3);
        this.a(var3);
        return var3;
    }

    public Collection a(bbr var1) {
        Collection var2 = (Collection)this.b.get(var1);
        return var2 == null ? Lists.newArrayList() : Lists.newArrayList(var2);
    }

    public bbj a(String var1, bbh var2) {
        Map var3 = (Map)this.c.get(var1);
        if (var3 == null) {
            var3 = Maps.newHashMap();
            this.c.put(var1, var3);
        }

        bbj var4 = (bbj)var3.get(var2);
        if (var4 == null) {
            var4 = new bbj(this, var2, var1);
            var3.put(var2, var4);
        }

        return var4;
    }

    public Collection i(bbh var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Map var4 : this.c.values()) {
            bbj var5 = (bbj)var4.get(var1);
            if (var5 != null) {
                var2.add(var5);
            }
        }

        Collections.sort(var2, bbj.a);
        return var2;
    }

    public Collection c() {
        return this.a.values();
    }

    public Collection d() {
        return this.c.keySet();
    }

    public void c(String var1) {
        Map var2 = (Map)this.c.remove(var1);
        if (var2 != null) {
            this.a(var1);
        }
    }

    public Collection e() {
        Collection var1 = this.c.values();
        ArrayList var2 = Lists.newArrayList();

        for (Map var4 : var1) {
            var2.addAll(var4.values());
        }

        return var2;
    }

    public Map d(String var1) {
        Map var2 = (Map)this.c.get(var1);
        if (var2 == null) {
            var2 = Maps.newHashMap();
        }

        return var2;
    }

    public void k(bbh var1) {
        this.a.remove(var1.b());

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.a(var2) == var1) {
                this.a(var2, null);
            }
        }

        List var5 = (List)this.b.get(var1.c());
        if (var5 != null) {
            var5.remove(var1);
        }

        for (Map var4 : this.c.values()) {
            var4.remove(var1);
        }

        this.c(var1);
    }

    public void a(int var1, bbh var2) {
        this.d[var1] = var2;
    }

    public bbh a(int var1) {
        return this.d[var1];
    }

    public bbi e(String var1) {
        return (bbi)this.e.get(var1);
    }

    public bbi f(String var1) {
        bbi var2 = this.e(var1);
        if (var2 != null) {
            throw new IllegalArgumentException("A team with the name '" + var1 + "' already exists!");
        }

        var2 = new bbi(this, var1);
        this.e.put(var1, var2);
        this.a(var2);
        return var2;
    }

    public void d(bbi var1) {
        this.e.remove(var1.b());

        for (String var3 : var1.d()) {
            this.f.remove(var3);
        }

        this.c(var1);
    }

    public boolean a(String var1, String var2) {
        if (!this.e.containsKey(var2)) {
            return false;
        }

        bbi var3 = this.e(var2);
        if (this.i(var1) != null) {
            this.g(var1);
        }

        this.f.put(var1, var3);
        var3.d().add(var1);
        return true;
    }

    public boolean g(String var1) {
        bbi var2 = this.i(var1);
        if (var2 != null) {
            this.a(var1, var2);
            return true;
        } else {
            return false;
        }
    }

    public void a(String var1, bbi var2) {
        if (this.i(var1) != var2) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + var2.b() + "'.");
        }

        this.f.remove(var1);
        var2.d().remove(var1);
    }

    public Collection f() {
        return this.e.keySet();
    }

    public Collection g() {
        return this.e.values();
    }

    public bbi i(String var1) {
        return (bbi)this.f.get(var1);
    }

    public void a(bbh var1) {
    }

    public void b(bbh var1) {
    }

    public void c(bbh var1) {
    }

    public void a(bbj var1) {
    }

    public void a(String var1) {
    }

    public void a(bbi var1) {
    }

    public void b(bbi var1) {
    }

    public void c(bbi var1) {
    }

    public static String b(int var0) {
        switch (var0) {
            case 0:
                return "list";
            case 1:
                return "sidebar";
            case 2:
                return "belowName";
            default:
                return null;
        }
    }

    public static int j(String var0) {
        if (var0.equalsIgnoreCase("list")) {
            return 0;
        } else if (var0.equalsIgnoreCase("sidebar")) {
            return 1;
        } else {
            return var0.equalsIgnoreCase("belowName") ? 2 : -1;
        }
    }
}

