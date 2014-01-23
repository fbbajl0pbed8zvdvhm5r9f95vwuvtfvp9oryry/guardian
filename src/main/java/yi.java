import java.util.List;
import java.util.UUID;

public class yi extends yr {
    private static final UUID b = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final tf br = new tf(b, "Attacking speed boost", 0.45, 0).a(false);
    private int bs;
    private int bt;
    private ru bu;

    public yi(ahn var1) {
        super(var1);
        this.ae = true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(a).a(0.0);
        this.a(yk.d).a(0.5);
        this.a(yk.e).a(5.0);
    }

    @Override
    protected boolean bn() {
        return false;
    }

    @Override
    public void m_() {
        if (this.bu != this.bo && !this.o.C) {
            te var1 = this.a(yk.d);
            var1.b(br);
            if (this.bo != null) {
                var1.a(br);
            }
        }

        this.bu = this.bo;
        if (this.bt > 0 && --this.bt == 0) {
            this.a("mob.zombiepig.zpigangry", (float)(this.bi() * 2.0F), ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        super.m_();
    }

    @Override
    public boolean bz() {
        return this.o.aa() != qs.a && this.o.b(this.C) && this.o.a(this, this.C).isEmpty() && !this.o.d(this.C);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Anger", (short)this.bs);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.bs = var1.e("Anger");
    }

    @Override
    protected ru bS() {
        return this.bs == 0 ? null : super.bS();
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        ru var3 = var1.j();
        if (var3 instanceof zh) {
            List var4 = this.o.b(this, this.C.b(32.0, 32.0, 32.0));

            for (int var5 = 0; var5 < var4.size(); var5++) {
                ru var6 = (ru)var4.get(var5);
                if (var6 instanceof yi) {
                    yi var7 = (yi)var6;
                    var7.c(var3);
                }
            }

            this.c(var3);
        }

        return super.a(var1, var2);
    }

    private void c(ru var1) {
        this.bo = var1;
        this.bs = 400 + this.Z.nextInt(400);
        this.bt = this.Z.nextInt(40);
    }

    @Override
    protected String v() {
        return "mob.zombiepig.zpig";
    }

    @Override
    protected String aV() {
        return "mob.zombiepig.zpighurt";
    }

    @Override
    protected String aW() {
        return "mob.zombiepig.zpigdeath";
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(2 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adp.bh, 1);
        }

        var3 = this.Z.nextInt(2 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.a(adp.bl, 1);
        }
    }

    @Override
    public boolean a(zh var1) {
        return false;
    }

    @Override
    protected void aX() {
        this.a(adp.k, 1);
    }

    @Override
    protected void bD() {
        this.c(0, new ado(adp.B));
    }

    @Override
    public su a(su var1) {
        super.a(var1);
        this.j(false);
        return var1;
    }
}

