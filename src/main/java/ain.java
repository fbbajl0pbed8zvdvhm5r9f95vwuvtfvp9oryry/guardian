import java.util.Random;

public class ain extends aif {
    public ain(int var1) {
        super(var1);
        this.au.clear();
        this.aj = ajz.m;
        this.al = ajz.m;
        this.as.z = -999;
        this.as.C = 2;
        this.as.E = 50;
        this.as.F = 10;
        this.au.clear();
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        super.a(var1, var2, var3);
        if (var2.nextInt(1000) == 0) {
            int var4 = var2.nextInt(16) + 8;
            int var5 = var2.nextInt(16) + 8;
            cw var6 = var1.m(var3.a(var4, 0, var5)).a();
            new asp().a(var1, var2, var6);
        }
    }
}

