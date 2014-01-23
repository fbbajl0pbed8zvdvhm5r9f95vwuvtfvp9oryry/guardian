public abstract class yh extends sz implements yc {
    public yh(ahn var1) {
        super(var1);
        this.d = 5;
    }

    @Override
    public void e() {
        this.be();
        float var1 = this.c(1.0F);
        if (var1 > 0.5F) {
            this.aU += 2;
        }

        super.e();
    }

    @Override
    public void m_() {
        super.m_();
        if (!this.o.C && this.o.aa() == qs.a) {
            this.E();
        }
    }

    @Override
    protected String K() {
        return "game.hostile.swim";
    }

    @Override
    protected String R() {
        return "game.hostile.swim.splash";
    }

    @Override
    protected ru bS() {
        zh var1 = this.o.b(this, 16.0);
        return var1 != null && this.q(var1) ? var1 : null;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (super.a(var1, var2)) {
            ru var3 = var1.j();
            if (this.l != var3 && this.m != var3) {
                if (var3 != this) {
                    this.bo = var3;
                }

                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    protected String aV() {
        return "game.hostile.hurt";
    }

    @Override
    protected String aW() {
        return "game.hostile.die";
    }

    @Override
    protected String n(int var1) {
        return var1 > 4 ? "game.hostile.hurt.fall.big" : "game.hostile.hurt.fall.small";
    }

    @Override
    public boolean o(ru var1) {
        float var2 = (float)this.a(yk.e).e();
        int var3 = 0;
        if (var1 instanceof sr) {
            var2 += agf.a(this, (sr)var1);
            var3 += agf.b(this, (sr)var1);
        }

        boolean var4 = var1.a(ri.a(this), var2);
        if (var4) {
            if (var3 > 0) {
                var1.g(-py.a(this.y * (float) Math.PI / 180.0F) * var3 * 0.5F, 0.1, py.b(this.y * (float) Math.PI / 180.0F) * var3 * 0.5F);
                this.v *= 0.6;
                this.x *= 0.6;
            }

            int var5 = agf.a(this);
            if (var5 > 0) {
                var1.e(var5 * 4);
            }

            if (var1 instanceof sr) {
                agf.a((sr)var1, this);
            }

            agf.b(this, var1);
        }

        return var4;
    }

    @Override
    protected void a(ru var1, float var2) {
        if (this.aB <= 0 && var2 < 2.0F && var1.C.e > this.C.b && var1.C.b < this.C.e) {
            this.aB = 20;
            this.o(var1);
        }
    }

    @Override
    public float a(cw var1) {
        return 0.5F - this.o.o(var1);
    }

    protected boolean j_() {
        cw var1 = new cw(this.s, this.C.b, this.u);
        if (this.o.b(ahy.a, var1) > this.Z.nextInt(32)) {
            return false;
        }

        int var2 = this.o.l(var1);
        if (this.o.Q()) {
            int var3 = this.o.ab();
            this.o.b(10);
            var2 = this.o.l(var1);
            this.o.b(var3);
        }

        return var2 <= this.Z.nextInt(8);
    }

    @Override
    public boolean bz() {
        return this.o.aa() != qs.a && this.j_() && super.bz();
    }

    @Override
    protected void aF() {
        super.aF();
        this.bf().b(yk.e);
    }

    @Override
    protected boolean aI() {
        return true;
    }
}

