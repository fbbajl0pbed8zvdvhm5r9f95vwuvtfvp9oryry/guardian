public class sl implements sf {
    private final ado a;

    public sl(ado var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ru var1) {
        if (!var1.aa()) {
            return false;
        } else if (!(var1 instanceof sr)) {
            return false;
        } else {
            sr var2 = (sr)var1;
            if (var2.p(ss.c(this.a)) != null) {
                return false;
            } else {
                return var2 instanceof ss ? ((ss)var2).bK() : var2 instanceof zh;
            }
        }
    }
}

