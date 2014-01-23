public class aeg extends adi {
    private aju b;
    private aju c;

    public aeg(int var1, float var2, aju var3, aju var4) {
        super(var1, var2, false);
        this.b = var3;
        this.c = var4;
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 != de.b) {
            return false;
        } else if (!var2.a(var4, var5, var1) || !var2.a(var4.a(), var5, var1)) {
            return false;
        } else if (var3.c(var4) == this.c && var3.d(var4.a())) {
            var3.b(var4.a(), this.b);
            var1.b--;
            return true;
        } else {
            return false;
        }
    }
}

