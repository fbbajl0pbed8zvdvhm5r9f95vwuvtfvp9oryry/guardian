import java.util.Random;

public class xe extends qn {
    private final ado b;
    private float c;
    private boolean d;

    public xe(ado var1, int var2) {
        super(var2);
        this.b = var1;
    }

    public ado a(Random var1) {
        ado var2 = this.b.m();
        if (this.c > 0.0F) {
            int var3 = (int)(this.c * this.b.l());
            int var4 = var2.l() - var1.nextInt(var1.nextInt(var3) + 1);
            if (var4 > var3) {
                var4 = var3;
            }

            if (var4 < 1) {
                var4 = 1;
            }

            var2.b(var4);
        }

        if (this.d) {
            agf.a(var1, var2, 30);
        }

        return var2;
    }

    public xe a(float var1) {
        this.c = var1;
        return this;
    }

    public xe a() {
        this.d = true;
        return this;
    }
}

