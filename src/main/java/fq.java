import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class fq implements fv {
    protected List a = Lists.newArrayList();
    private fz b;

    @Override
    public fv a(fv var1) {
        var1.b().a(this.b());
        this.a.add(var1);
        return this;
    }

    @Override
    public List a() {
        return this.a;
    }

    @Override
    public fv a(String var1) {
        return this.a(new gc(var1));
    }

    @Override
    public fv a(fz var1) {
        this.b = var1;

        for (fv var3 : this.a) {
            var3.b().a(this.b());
        }

        return this;
    }

    @Override
    public fz b() {
        if (this.b == null) {
            this.b = new fz();

            for (fv var2 : this.a) {
                var2.b().a(this.b);
            }
        }

        return this.b;
    }

    @Override
    public Iterator iterator() {
        return Iterators.concat(Iterators.forArray(this), a(this.a));
    }

    @Override
    public final String c() {
        StringBuilder var1 = new StringBuilder();

        for (fv var3 : this) {
            var1.append(var3.e());
        }

        return var1.toString();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public final String d() {
        StringBuilder var1 = new StringBuilder();

        for (fv var3 : this) {
            var1.append(var3.b().k());
            var1.append(var3.e());
            var1.append(a.v);
        }

        return var1.toString();
    }

    public static Iterator a(Iterable var0) {
        Iterator var1 = Iterators.concat(Iterators.transform(var0.iterator(), new fr()));
        return Iterators.transform(var1, new fs());
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof fq)) {
            return false;
        }

        fq var2 = (fq)var1;
        return this.a.equals(var2.a) && this.b().equals(var2.b());
    }

    @Override
    public int hashCode() {
        return 31 * this.b.hashCode() + this.a.hashCode();
    }

    @Override
    public String toString() {
        return "BaseComponent{style=" + this.b + ", siblings=" + this.a + '}';
    }
}

