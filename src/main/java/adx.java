public class adx extends adm {
    public adx() {
        this.a(ace.i);
    }

    @Override
    public boolean a(ado var1, zh var2, sr var3) {
        if (!var1.u()) {
            return false;
        } else if (var3 instanceof ss) {
            ss var4 = (ss)var3;
            var4.a(var1.s());
            var4.bG();
            var1.b--;
            return true;
        } else {
            return super.a(var1, var2, var3);
        }
    }
}

