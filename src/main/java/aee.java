public class aee extends adm {
    public aee() {
        this.h = 1;
        this.a(ace.e);
    }

    @Override
    public boolean a(ado var1, zh var2, sr var3) {
        if (var3 instanceof wn) {
            wn var4 = (wn)var3;
            if (!var4.ca() && !var4.g()) {
                var4.i(true);
                var4.o.a(var4, "mob.horse.leather", 0.5F, 1.0F);
                var1.b--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean a(ado var1, sr var2, sr var3) {
        this.a(var1, (zh)null, var2);
        return true;
    }
}

