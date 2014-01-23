import java.util.Random;

class yz implements zc {
    public ado a;
    public zd b;

    public yz(adm var1, zd var2) {
        this.a = new ado(var1);
        this.b = var2;
    }

    @Override
    public void a(agy var1, Random var2) {
        int var3 = 1;
        if (this.b != null) {
            var3 = this.b.a(var2);
        }

        ado var4 = new ado(adp.bC, var3, 0);
        ado var5 = new ado(this.a.b(), 1, this.a.k());
        var5 = agf.a(var2, var5, 5 + var2.nextInt(15));
        var1.add(new agx(var4, var5));
    }
}

