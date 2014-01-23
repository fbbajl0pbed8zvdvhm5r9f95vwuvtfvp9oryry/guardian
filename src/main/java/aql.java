public class aql extends app {
    public byte a;
    public boolean f;

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("note", this.a);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.a = var1.d("note");
        if (this.a < 0) {
            this.a = 0;
        }

        if (this.a > 24) {
            this.a = 24;
        }
    }

    public void a() {
        this.a = (byte)((this.a + 1) % 25);
        this.f();
    }

    public void a(ahn var1, cw var2) {
        if (var1.c(var2.a()).o() == ayc.a) {
            ayc var3 = var1.c(var2.b()).o();
            byte var4 = 0;
            if (var3 == ayc.e) {
                var4 = 1;
            }

            if (var3 == ayc.p) {
                var4 = 2;
            }

            if (var3 == ayc.s) {
                var4 = 3;
            }

            if (var3 == ayc.d) {
                var4 = 4;
            }

            var1.c(var2, ajz.B, var4, this.a);
        }
    }
}

