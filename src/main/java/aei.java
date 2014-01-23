public class aei extends adm {
    public aei() {
        this.e(1);
        this.f(238);
        this.a(ace.i);
    }

    @Override
    public boolean a(ado var1, ahn var2, aju var3, cw var4, sr var5) {
        if (var3.o() != ayc.j && var3 != ajz.G && var3 != ajz.H && var3 != ajz.bd && var3 != ajz.bD) {
            return super.a(var1, var2, var3, var4, var5);
        }

        var1.a(1, var5);
        return true;
    }

    @Override
    public boolean b(aju var1) {
        return var1 == ajz.G || var1 == ajz.af || var1 == ajz.bD;
    }

    @Override
    public float a(ado var1, aju var2) {
        if (var2 == ajz.G || var2.o() == ayc.j) {
            return 15.0F;
        } else {
            return var2 == ajz.L ? 5.0F : super.a(var1, var2);
        }
    }
}

