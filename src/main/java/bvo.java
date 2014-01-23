import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bvo implements Comparable {
    private final bvv a;
    private final int b;
    private final int c;
    private final int d;
    private boolean e;
    private float f = 1.0F;

    public bvo(bvv var1, int var2) {
        this.a = var1;
        this.b = var1.a();
        this.c = var1.b();
        this.d = var2;
        this.e = bvn.a(this.c, var2) > bvn.a(this.b, var2);
    }

    public bvv a() {
        return this.a;
    }

    public int b() {
        return this.e ? bvn.a((int)(this.c * this.f), this.d) : bvn.a((int)(this.b * this.f), this.d);
    }

    public int c() {
        return this.e ? bvn.a((int)(this.b * this.f), this.d) : bvn.a((int)(this.c * this.f), this.d);
    }

    public void d() {
        this.e = !this.e;
    }

    public boolean e() {
        return this.e;
    }

    public void a(int var1) {
        if (this.b > var1 && this.c > var1) {
            this.f = (float)var1 / Math.min(this.b, this.c);
        }
    }

    @Override
    public String toString() {
        return "Holder{width=" + this.b + ", height=" + this.c + '}';
    }

    public int a(bvo var1) {
        int var2;
        if (this.c() == var1.c()) {
            if (this.b() == var1.b()) {
                if (this.a.g() == null) {
                    return var1.a.g() == null ? 0 : -1;
                }

                return this.a.g().compareTo(var1.a.g());
            }

            var2 = this.b() < var1.b() ? 1 : -1;
        } else {
            var2 = this.c() < var1.c() ? 1 : -1;
        }

        return var2;
    }
}

