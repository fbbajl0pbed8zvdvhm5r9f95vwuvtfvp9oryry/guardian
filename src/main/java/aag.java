class aag extends abk {
    aag(aae var1, qq var2, int var3, int var4, int var5, ahn var6, cw var7) {
        super(var2, var3, var4, var5);
        this.c = var1;
        this.a = var6;
        this.b = var7;
    }

    @Override
    public boolean a(ado var1) {
        return false;
    }

    @Override
    public boolean a(zh var1) {
        return (var1.bE.d || var1.bF >= this.c.a) && this.c.a > 0 && this.e();
    }

    @Override
    public void a(zh var1, ado var2) {
        if (!var1.bE.d) {
            var1.a(-this.c.a);
        }

        aae.a(this.c).a(0, null);
        if (aae.b(this.c) > 0) {
            ado var3 = aae.a(this.c).a(1);
            if (var3 != null && var3.b > aae.b(this.c)) {
                var3.b = var3.b - aae.b(this.c);
                aae.a(this.c).a(1, var3);
            } else {
                aae.a(this.c).a(1, null);
            }
        } else {
            aae.a(this.c).a(1, null);
        }

        this.c.a = 0;
        if (!var1.bE.d && !this.a.C && this.a.c(this.b) == ajz.bQ && var1.aK().nextFloat() < 0.12F) {
            int var6 = this.a.g(this.b);
            int var4 = var6 & 3;
            int var5 = var6 >> 2;
            if (++var5 > 2) {
                this.a.h(this.b);
                this.a.b(1020, this.b, 0);
            } else {
                this.a.a(this.b, var4 | var5 << 2, 2);
                this.a.b(1021, this.b, 0);
            }
        } else if (!this.a.C) {
            this.a.b(1021, this.b, 0);
        }
    }
}

