public class acv extends adm {
    public acv() {
        this.h = 16;
        this.a(ace.l);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (!var3.bE.d) {
            var1.b--;
        }

        var2.a((ru)var3, "random.bow", 0.5F, 0.4F / (g.nextFloat() * 0.4F + 0.8F));
        if (!var2.C) {
            var2.d(new zv(var2, var3));
        }

        return var1;
    }
}

