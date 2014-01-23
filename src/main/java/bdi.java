import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdi {
    private int a;
    private int b;
    private double c;
    private double d;
    private int e;

    public bdi(bby var1, int var2, int var3) {
        this.a = var2;
        this.b = var3;
        this.e = 1;
        boolean var4 = var1.b();
        int var5 = var1.u.aI;
        if (var5 == 0) {
            var5 = 1000;
        }

        while (this.e < var5 && this.a / (this.e + 1) >= 320 && this.b / (this.e + 1) >= 240) {
            this.e++;
        }

        if (var4 && this.e % 2 != 0 && this.e != 1) {
            this.e--;
        }

        this.c = (double)this.a / this.e;
        this.d = (double)this.b / this.e;
        this.a = py.f(this.c);
        this.b = py.f(this.d);
    }

    public int a() {
        return this.a;
    }

    public int b() {
        return this.b;
    }

    public double c() {
        return this.c;
    }

    public double d() {
        return this.d;
    }

    public int e() {
        return this.e;
    }
}

