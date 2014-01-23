import java.util.Random;

public class aiv extends aif {
    private boolean aD;

    public aiv(int var1, boolean var2) {
        super(var1);
        this.aD = var2;
        if (var2) {
            this.as.z = 2;
        } else {
            this.as.z = 50;
        }

        this.as.B = 25;
        this.as.A = 4;
        if (!var2) {
            this.at.add(new aii(wm.class, 2, 1, 1));
        }

        this.au.add(new aii(wf.class, 10, 4, 4));
    }

    @Override
    public asf a(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.aB;
        } else if (var1.nextInt(2) == 0) {
            return new ast(3, 0);
        } else {
            return !this.aD && var1.nextInt(3) == 0 ? new atc(false, 10, 20, 3, 3) : new att(false, 4 + var1.nextInt(7), 3, 3, true);
        }
    }

    @Override
    public asr b(Random var1) {
        return var1.nextInt(4) == 0 ? new ats(ajz.H, 2) : new ats(ajz.H, 1);
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        super.a(var1, var2, var3);
        int var4 = var2.nextInt(16) + 8;
        int var5 = var2.nextInt(16) + 8;
        int var6 = var2.nextInt(var1.m(var3.a(var4, 0, var5)).o() * 2);
        new atf().a(var1, var2, var3.a(var4, var6, var5));
        atu var9 = new atu();

        for (int var10 = 0; var10 < 50; var10++) {
            var6 = var2.nextInt(16) + 8;
            short var7 = 128;
            int var8 = var2.nextInt(16) + 8;
            var9.a(var1, var2, var3.a(var6, 128, var8));
        }
    }
}

