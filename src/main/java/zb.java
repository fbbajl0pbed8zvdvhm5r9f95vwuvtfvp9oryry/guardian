import java.util.Random;

class zb implements zc {
    public ado a;
    public zd b;

    public zb(adm var1, zd var2) {
        this.a = new ado(var1);
        this.b = var2;
    }

    public zb(ado var1, zd var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(agy var1, Random var2) {
        int var3 = 1;
        if (this.b != null) {
            var3 = this.b.a(var2);
        }

        ado var4;
        ado var5;
        if (var3 < 0) {
            var4 = new ado(adp.bC, 1, 0);
            var5 = new ado(this.a.b(), -var3, this.a.k());
        } else {
            var4 = new ado(adp.bC, var3, 0);
            var5 = new ado(this.a.b(), 1, this.a.k());
        }

        var1.add(new agx(var4, var5));
    }
}

