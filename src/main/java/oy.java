import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class oy {
    public final String e;
    private final fv a;
    public boolean f;
    private final pd b;
    private final bbr c;
    private Class d;
    private static NumberFormat k = NumberFormat.getIntegerInstance(Locale.US);
    public static pd g = new oz();
    private static DecimalFormat l = new DecimalFormat("########0.00");
    public static pd h = new pa();
    public static pd i = new pb();
    public static pd j = new pc();

    public oy(String var1, fv var2, pd var3) {
        this.e = var1;
        this.a = var2;
        this.b = var3;
        this.c = new bbs(this);
        bbr.a.put(this.c.a(), this.c);
    }

    public oy(String var1, fv var2) {
        this(var1, var2, g);
    }

    public oy i() {
        this.f = true;
        return this;
    }

    public oy h() {
        if (pg.a.containsKey(this.e)) {
            throw new RuntimeException("Duplicate stat id: \"" + ((oy)pg.a.get(this.e)).a + "\" and \"" + this.a + "\" at id " + this.e);
        }

        pg.b.add(this);
        pg.a.put(this.e, this);
        return this;
    }

    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String a(int var1) {
        return this.b.a(var1);
    }

    public fv e() {
        fv var1 = this.a.f();
        var1.b().a(a.h);
        var1.b().a(new fx(fy.b, new gc(this.e)));
        return var1;
    }

    public fv j() {
        fv var1 = this.e();
        fv var2 = new gc("[").a(var1).a("]");
        var2.a(var1.b());
        return var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            oy var2 = (oy)var1;
            return this.e.equals(var2.e);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.e.hashCode();
    }

    @Override
    public String toString() {
        return "Stat{id=" + this.e + ", nameId=" + this.a + ", awardLocallyOnly=" + this.f + ", formatter=" + this.b + ", objectiveCriteria=" + this.c + '}';
    }

    public bbr k() {
        return this.c;
    }

    public Class l() {
        return this.d;
    }

    public oy b(Class var1) {
        this.d = var1;
        return this;
    }
}

