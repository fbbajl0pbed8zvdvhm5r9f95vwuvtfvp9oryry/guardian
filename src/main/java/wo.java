import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class wo extends we {
    private final aao bs = new aao(new wp(this), 2, 1);
    public static final float[][] br = new float[][]{
        {1.0F, 1.0F, 1.0F},
        {0.85F, 0.5F, 0.2F},
        {0.7F, 0.3F, 0.85F},
        {0.4F, 0.6F, 0.85F},
        {0.9F, 0.9F, 0.2F},
        {0.5F, 0.8F, 0.1F},
        {0.95F, 0.5F, 0.65F},
        {0.3F, 0.3F, 0.3F},
        {0.6F, 0.6F, 0.6F},
        {0.3F, 0.5F, 0.6F},
        {0.5F, 0.25F, 0.7F},
        {0.2F, 0.3F, 0.7F},
        {0.4F, 0.3F, 0.2F},
        {0.4F, 0.5F, 0.2F},
        {0.6F, 0.2F, 0.2F},
        {0.1F, 0.1F, 0.1F}
    };
    private int bt;
    private tz bu = new tz(this);

    public wo(ahn var1) {
        super(var1);
        this.a((float)0.9F, 1.3F);
        this.o().a(true);
        this.e.a(0, new ub(this));
        this.e.a(1, new ux(this, 1.25));
        this.e.a(2, new tw(this, 1.0));
        this.e.a(3, new vi(this, 1.1, adp.O, false));
        this.e.a(4, new ud(this, 1.1));
        this.e.a(5, this.bu);
        this.e.a(6, new va(this, 1.0));
        this.e.a(7, new uk(this, zh.class, 6.0F));
        this.e.a(8, new uz(this));
        this.bs.a(0, new ado(adp.aR, 1, 0));
        this.bs.a(1, new ado(adp.aR, 1, 0));
    }

    @Override
    protected boolean bn() {
        return true;
    }

    @Override
    protected void bq() {
        this.bt = this.bu.f();
        super.bq();
    }

    @Override
    public void e() {
        if (this.o.C) {
            this.bt = Math.max(0, this.bt - 1);
        }

        super.e();
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(8.0);
        this.a(yk.d).a(0.23F);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)0));
    }

    @Override
    protected void b(boolean var1, int var2) {
        if (!this.cb()) {
            this.a(new ado(adm.a(ajz.L), 1, this.ca()), 0.0F);
        }
    }

    @Override
    protected adm w() {
        return adm.a(ajz.L);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 10) {
            this.bt = 40;
        } else {
            super.a(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float o(float var1) {
        if (this.bt <= 0) {
            return 0.0F;
        } else if (this.bt >= 4 && this.bt <= 36) {
            return 1.0F;
        } else {
            return this.bt < 4 ? (this.bt - var1) / 4.0F : -(this.bt - 40 - var1) / 4.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public float p(float var1) {
        if (this.bt > 4 && this.bt <= 36) {
            float var2 = (this.bt - 4 - var1) / 32.0F;
            return (float) (Math.PI / 5) + 0.21991149F * py.a(var2 * 28.7F);
        } else {
            return this.bt > 0 ? (float) (Math.PI / 5) : this.z / (180.0F / (float)Math.PI);
        }
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.aZ && !this.cb() && !this.g()) {
            if (!this.o.C) {
                this.i(true);
                int var3 = 1 + this.Z.nextInt(3);

                for (int var4 = 0; var4 < var3; var4++) {
                    xj var5 = this.a(new ado(adm.a(ajz.L), 1, this.ca()), 1.0F);
                    var5.w = var5.w + this.Z.nextFloat() * 0.05F;
                    var5.v = var5.v + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.1F;
                    var5.x = var5.x + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.1F;
                }
            }

            var2.a(1, var1);
            this.a("mob.sheep.shear", (float)1.0F, 1.0F);
        }

        return super.a(var1);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Sheared", this.cb());
        var1.a("Color", (byte)this.ca());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.i(var1.n("Sheared"));
        this.r(var1.d("Color"));
    }

    @Override
    protected String v() {
        return "mob.sheep.say";
    }

    @Override
    protected String aV() {
        return "mob.sheep.say";
    }

    @Override
    protected String aW() {
        return "mob.sheep.say";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.sheep.step", (float)0.15F, 1.0F);
    }

    public int ca() {
        return this.af.a(16) & 15;
    }

    public void r(int var1) {
        byte var2 = this.af.a(16);
        this.af.b(16, (byte)(var2 & 240 | var1 & 15));
    }

    public boolean cb() {
        return (this.af.a(16) & 16) != 0;
    }

    public void i(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 16));
        } else {
            this.af.b(16, (byte)(var2 & -17));
        }
    }

    public static int a(Random var0) {
        int var1 = var0.nextInt(100);
        if (var1 < 5) {
            return 15;
        } else if (var1 < 10) {
            return 7;
        } else if (var1 < 15) {
            return 8;
        } else if (var1 < 18) {
            return 12;
        } else {
            return var0.nextInt(500) == 0 ? 6 : 0;
        }
    }

    public wo b(rr var1) {
        wo var2 = (wo)var1;
        wo var3 = new wo(this.o);
        int var4 = this.a(this, var2);
        var3.r(15 - var4);
        return var3;
    }

    @Override
    public void r() {
        this.i(false);
        if (this.g()) {
            this.a(60);
        }
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        this.r(a(this.o.r));
        return var1;
    }

    private int a(we var1, we var2) {
        int var3 = this.b(var1);
        int var4 = this.b(var2);
        this.bs.a(0).b(var3);
        this.bs.a(1).b(var4);
        ado var5 = afo.a().a(this.bs, ((wo)var1).o);
        int var6;
        if (var5 != null && var5.b() == adp.aR) {
            var6 = var5.k();
        } else {
            var6 = this.o.r.nextBoolean() ? var3 : var4;
        }

        return var6;
    }

    private int b(we var1) {
        return 15 - ((wo)var1).ca();
    }
}

