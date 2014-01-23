public class abh extends rb {
    private aqd a;

    public abh() {
        super("container.enderchest", false, 27);
    }

    public void a(aqd var1) {
        this.a = var1;
    }

    public void a(ei var1) {
        for (int var2 = 0; var2 < this.k_(); var2++) {
            this.a(var2, null);
        }

        for (int var5 = 0; var5 < var1.c(); var5++) {
            ea var3 = var1.b(var5);
            int var4 = var3.d("Slot") & 255;
            if (var4 >= 0 && var4 < this.k_()) {
                this.a(var4, ado.a(var3));
            }
        }
    }

    public ei j() {
        ei var1 = new ei();

        for (int var2 = 0; var2 < this.k_(); var2++) {
            ado var3 = this.a(var2);
            if (var3 != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var2);
                var3.b(var4);
                var1.a(var4);
            }
        }

        return var1;
    }

    @Override
    public boolean a(zh var1) {
        return this.a != null && !this.a.a(var1) ? false : super.a(var1);
    }

    @Override
    public void g() {
        if (this.a != null) {
            this.a.a();
        }

        super.g();
    }

    @Override
    public void l_() {
        if (this.a != null) {
            this.a.b();
        }

        super.l_();
        this.a = null;
    }
}

