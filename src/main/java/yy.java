import java.util.Random;

class yy implements zc {
    public yy() {
    }

    @Override
    public void a(agy var1, Random var2) {
        agd var3 = agd.b[var2.nextInt(agd.b.length)];
        int var4 = py.a(var2, var3.d(), var3.b());
        ado var5 = adp.bR.a(new agm(var3, var4));
        int var6 = 2 + var2.nextInt(5 + var4 * 10) + 3 * var4;
        if (var6 > 64) {
            var6 = 64;
        }

        var1.add(new agx(new ado(adp.aG), new ado(adp.bC, var6), var5));
    }
}

