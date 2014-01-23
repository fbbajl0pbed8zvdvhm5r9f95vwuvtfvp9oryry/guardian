import java.util.Random;

public class aje extends aiy {
    public aje(int var1, aif var2) {
        super(var1, var2);
        this.as.z = 2;
        this.as.A = 2;
        this.as.B = 5;
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        this.aj = ajz.c;
        this.ak = 0;
        this.al = ajz.d;
        if (var7 > 1.75) {
            this.aj = ajz.b;
            this.al = ajz.b;
        } else if (var7 > -0.5) {
            this.aj = ajz.d;
            this.ak = 1;
        }

        this.b(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        this.as.a(var1, var2, this, var3);
    }
}

