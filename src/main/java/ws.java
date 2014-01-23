import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ws extends wk {
    private int b;
    vy a;
    private int br;
    private int bs;

    public ws(ahn var1) {
        super(var1);
        this.a((float)1.4F, 2.9F);
        this.o().a(true);
        this.e.a(1, new un(this, 1.0, true));
        this.e.a(2, new us(this, 0.9, 32.0F));
        this.e.a(3, new up(this, 0.6, true));
        this.e.a(4, new ur(this, 1.0));
        this.e.a(5, new uv(this));
        this.e.a(6, new va(this, 0.6));
        this.e.a(7, new uk(this, zh.class, 6.0F));
        this.e.a(8, new uz(this));
        this.f.a(1, new vl(this));
        this.f.a(2, new vm(this, false));
        this.f.a(3, new vn(this, ss.class, 0, false, true, yc.c));
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)0));
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void bs() {
        if (--this.b <= 0) {
            this.b = 70 + this.Z.nextInt(50);
            this.a = this.o.ae().a(new cw(this), 32);
            if (this.a == null) {
                this.bY();
            } else {
                cw var1 = this.a.a();
                this.a(var1, (int)(this.a.b() * 0.6F));
            }
        }

        super.bs();
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(100.0);
        this.a(yk.d).a(0.25);
    }

    @Override
    protected int j(int var1) {
        return var1;
    }

    @Override
    protected void p(ru var1) {
        if (var1 instanceof yc && this.aK().nextInt(20) == 0) {
            this.d((sr)var1);
        }

        super.p(var1);
    }

    @Override
    public void e() {
        super.e();
        if (this.br > 0) {
            this.br--;
        }

        if (this.bs > 0) {
            this.bs--;
        }

        if (this.v * this.v + this.x * this.x > 2.5000003E-7F && this.Z.nextInt(5) == 0) {
            int var1 = py.c(this.s);
            int var2 = py.c(this.t - 0.2F - this.L);
            int var3 = py.c(this.u);
            aju var4 = this.o.c(new cw(var1, var2, var3));
            if (var4.o() != ayc.a) {
                this.o
                    .a(
                        "blockcrack_" + aju.b(var4) + "_" + this.o.g(new cw(var1, var2, var3)),
                        this.s + (this.Z.nextFloat() - 0.5) * this.M,
                        this.C.b + 0.1,
                        this.u + (this.Z.nextFloat() - 0.5) * this.M,
                        4.0 * (this.Z.nextFloat() - 0.5),
                        0.5,
                        (this.Z.nextFloat() - 0.5) * 4.0
                    );
            }
        }
    }

    @Override
    public boolean a(Class var1) {
        return this.cd() && zh.class.isAssignableFrom(var1) ? false : super.a(var1);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("PlayerCreated", this.cd());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.i(var1.n("PlayerCreated"));
    }

    @Override
    public boolean o(ru var1) {
        this.br = 10;
        this.o.a(this, (byte)4);
        boolean var2 = var1.a(ri.a(this), 7 + this.Z.nextInt(15));
        if (var2) {
            var1.w += 0.4F;
        }

        this.a("mob.irongolem.throw", (float)1.0F, 1.0F);
        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 4) {
            this.br = 10;
            this.a("mob.irongolem.throw", (float)1.0F, 1.0F);
        } else if (var1 == 11) {
            this.bs = 400;
        } else {
            super.a(var1);
        }
    }

    public vy ca() {
        return this.a;
    }

    public void a(boolean var1) {
        this.bs = var1 ? 400 : 0;
        this.o.a(this, (byte)11);
    }

    @Environment(EnvType.CLIENT)
    public int cb() {
        return this.br;
    }

    @Override
    protected String aV() {
        return "mob.irongolem.hit";
    }

    @Override
    protected String aW() {
        return "mob.irongolem.death";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.irongolem.walk", (float)1.0F, 1.0F);
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adm.a(ajz.O), 1, 0.0F);
        }

        int var6 = 3 + this.Z.nextInt(3);

        for (int var5 = 0; var5 < var6; var5++) {
            this.a(adp.j, 1);
        }
    }

    public int cc() {
        return this.bs;
    }

    public boolean cd() {
        return (this.af.a(16) & 1) != 0;
    }

    public void i(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 1));
        } else {
            this.af.b(16, (byte)(var2 & -2));
        }
    }

    @Override
    public void a(ri var1) {
        if (!this.cd() && this.aR != null && this.a != null) {
            this.a.a(this.aR.b_(), -5);
        }

        super.a(var1);
    }
}

