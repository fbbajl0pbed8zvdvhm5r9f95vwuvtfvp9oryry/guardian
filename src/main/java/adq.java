import java.util.List;

public class adq extends adm {
    public adq() {
        this.a(ace.i);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        aju var9 = var3.c(var4);
        if (var9.b() == 11) {
            if (var3.C) {
                return true;
            }

            a(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    public static boolean a(zh var0, ahn var1, cw var2) {
        sq var3 = sq.b(var1, var2.n(), var2.o(), var2.p());
        boolean var4 = false;
        double var5 = 7.0;
        List var7 = var1.a(ss.class, new bbd(var2.n() - var5, var2.o() - var5, var2.p() - var5, var2.n() + var5, var2.o() + var5, var2.p() + var5));
        if (var7 != null) {
            for (ss var9 : var7) {
                if (var9.bO() && var9.bP() == var0) {
                    if (var3 == null) {
                        var3 = sq.a(var1, var2.n(), var2.o(), var2.p());
                    }

                    var9.a(var3, true);
                    var4 = true;
                }
            }
        }

        return var4;
    }
}

