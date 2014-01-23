import org.apache.commons.lang3.tuple.ImmutablePair;

public class yl extends yh {
    private int a;

    public yl(ahn var1) {
        super(var1);
        this.a((float)0.3F, 0.7F);
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(8.0);
        this.a(yk.d).a(0.6F);
        this.a(yk.e).a(1.0);
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected ru bS() {
        double var1 = 8.0;
        return this.o.b(this, var1);
    }

    @Override
    protected String v() {
        return "mob.silverfish.say";
    }

    @Override
    protected String aV() {
        return "mob.silverfish.hit";
    }

    @Override
    protected String aW() {
        return "mob.silverfish.kill";
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (this.a <= 0 && (var1 instanceof rj || var1 == ri.k)) {
            this.a = 20;
        }

        return super.a(var1, var2);
    }

    @Override
    protected void a(ru var1, float var2) {
        if (this.aB <= 0 && var2 < 1.2F && var1.C.e > this.C.b && var1.C.b < this.C.e) {
            this.aB = 20;
            this.o(var1);
        }
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.silverfish.step", (float)0.15F, 1.0F);
    }

    @Override
    protected adm w() {
        return adm.d(0);
    }

    @Override
    public void m_() {
        this.aM = this.y;
        super.m_();
    }

    @Override
    protected void bt() {
        super.bt();
        if (!this.o.C) {
            if (this.a > 0) {
                this.a--;
                if (this.a == 0) {
                    cw var1 = new cw(this);
                    boolean var2 = false;

                    for (byte var3 = 0; !var2 && var3 <= 5 && var3 >= -5; var3 = (byte)(var3 <= 0 ? 1 - var3 : 0 - var3)) {
                        for (byte var4 = 0; !var2 && var4 <= 10 && var4 >= -10; var4 = (byte)(var4 <= 0 ? 1 - var4 : 0 - var4)) {
                            for (byte var5 = 0; !var2 && var5 <= 10 && var5 >= -10; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                                cw var6 = var1.a(var4, var3, var5);
                                if (this.o.c(var6) == ajz.aU) {
                                    if (!this.o.P().b("mobGriefing")) {
                                        int var7 = this.o.g(var6);
                                        ImmutablePair var8 = amt.b(var7);
                                        this.o.d(var6, (aju)var8.getLeft(), (Integer)var8.getRight(), 3);
                                    } else {
                                        this.o.a(var6, false);
                                    }

                                    ajz.aU.b(this.o, var6, 0);
                                    if (this.Z.nextBoolean()) {
                                        var2 = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (this.bo == null && !this.bT()) {
                cw var9 = new cw(this.s, this.t + 0.5, this.u).a(de.a(this.Z));
                aju var10 = this.o.c(var9);
                int var11 = this.o.g(var9);
                if (amt.a(var10, var11)) {
                    this.o.d(var9, ajz.aU, amt.b(var10, var11), 3);
                    this.u();
                    this.E();
                } else {
                    this.bR();
                }
            } else if (this.bo != null && !this.bT()) {
                this.bo = null;
            }
        }
    }

    @Override
    public float a(cw var1) {
        return this.o.c(var1.b()) == ajz.b ? 10.0F : super.a(var1);
    }

    @Override
    protected boolean j_() {
        return true;
    }

    @Override
    public boolean bz() {
        if (super.bz()) {
            zh var1 = this.o.a(this, 5.0);
            return var1 == null;
        } else {
            return false;
        }
    }

    @Override
    public sv bg() {
        return sv.c;
    }
}

