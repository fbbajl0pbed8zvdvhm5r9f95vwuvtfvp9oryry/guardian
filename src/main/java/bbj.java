import java.util.Comparator;
import java.util.List;

public class bbj {
    public static final Comparator a = new bbk();
    private final bbm b;
    private final bbh c;
    private final String d;
    private int e;

    public bbj(bbm var1, bbh var2, String var3) {
        this.b = var1;
        this.c = var2;
        this.d = var3;
    }

    public void a(int var1) {
        if (this.c.c().b()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.c(this.c() + var1);
    }

    public void b(int var1) {
        if (this.c.c().b()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.c(this.c() - var1);
    }

    public void a() {
        if (this.c.c().b()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.a(1);
    }

    public int c() {
        return this.e;
    }

    public void c(int var1) {
        int var2 = this.e;
        this.e = var1;
        if (var2 != var1) {
            this.f().a(this);
        }
    }

    public bbh d() {
        return this.c;
    }

    public String e() {
        return this.d;
    }

    public bbm f() {
        return this.b;
    }

    public void a(List var1) {
        this.c(this.c.c().a(var1));
    }
}

