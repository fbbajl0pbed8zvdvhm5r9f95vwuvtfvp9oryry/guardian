import java.util.Collections;
import java.util.List;

public class vn extends vt {
    private final Class a;
    private final int b;
    private final vp e;
    private final sf f;
    private sr g;

    public vn(sz var1, Class var2, int var3, boolean var4) {
        this(var1, var2, var3, var4, false);
    }

    public vn(sz var1, Class var2, int var3, boolean var4, boolean var5) {
        this(var1, var2, var3, var4, var5, null);
    }

    public vn(sz var1, Class var2, int var3, boolean var4, boolean var5, sf var6) {
        super(var1, var4, var5);
        this.a = var2;
        this.b = var3;
        this.e = new vp(var1);
        this.a(1);
        this.f = new vo(this, var6);
    }

    @Override
    public boolean a() {
        if (this.b > 0 && this.c.aK().nextInt(this.b) != 0) {
            return false;
        }

        double var1 = this.f();
        List var3 = this.c.o.a(this.a, this.c.C.b(var1, 4.0, var1), this.f);
        Collections.sort(var3, this.e);
        if (var3.isEmpty()) {
            return false;
        }

        this.g = (sr)var3.get(0);
        return true;
    }

    @Override
    public void c() {
        this.c.d(this.g);
        super.c();
    }
}

