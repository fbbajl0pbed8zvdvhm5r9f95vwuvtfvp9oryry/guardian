import java.util.Random;

class za implements zc {
    public ado a;
    public zd b;
    public ado c;
    public zd d;

    public za(adm var1, zd var2, adm var3, zd var4) {
        this.a = new ado(var1);
        this.b = var2;
        this.c = new ado(var3);
        this.d = var4;
    }

    @Override
    public void a(agy var1, Random var2) {
        int var3 = 1;
        if (this.b != null) {
            var3 = this.b.a(var2);
        }

        int var4 = 1;
        if (this.d != null) {
            var4 = this.d.a(var2);
        }

        var1.add(new agx(new ado(this.a.b(), var3, this.a.k()), new ado(adp.bC), new ado(this.c.b(), var4, this.c.k())));
    }
}

