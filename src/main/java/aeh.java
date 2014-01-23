public class aeh extends adm {
    private aju a;
    private aju b;

    public aeh(aju var1, aju var2) {
        this.a = var1;
        this.b = var2;
        this.a(ace.l);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 != de.b) {
            return false;
        } else if (!var2.a(var4, var5, var1) || !var2.a(var4.a(), var5, var1)) {
            return false;
        } else if (var3.c(var4) == this.b && var3.d(var4.a())) {
            var3.b(var4.a(), this.a);
            var1.b--;
            return true;
        } else {
            return false;
        }
    }
}

