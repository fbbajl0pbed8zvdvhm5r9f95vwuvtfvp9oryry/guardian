import java.util.List;

final class abn extends cz {
    @Override
    protected ado b(cx var1, ado var2) {
        cw var3 = var1.d().a(ald.b(var1.f()));
        int var4 = var3.n();
        int var5 = var3.o();
        int var6 = var3.p();
        bbd var7 = new bbd(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1);
        List var8 = var1.i().a(sr.class, var7, new sl(var2));
        if (var8.size() > 0) {
            sr var9 = (sr)var8.get(0);
            int var10 = var9 instanceof zh ? 1 : 0;
            int var11 = ss.c(var2);
            ado var12 = var2.m();
            var12.b = 1;
            var9.c(var11 - var10, var12);
            if (var9 instanceof ss) {
                ((ss)var9).a(var11, 2.0F);
            }

            var2.b--;
            return var2;
        } else {
            return super.b(var1, var2);
        }
    }
}

