import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bet extends bdj {
    bet(bes var1, int var2, int var3, int var4, int var5, int var6, String var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.o = var1;
    }

    @Override
    public void a(bzf var1) {
        bze var2 = var1.a(bye.g, bye.e, bye.f, bye.h, bye.d);
        if (var2 != null) {
            var1.a(byd.a(var2.c(), 0.5F));
        }
    }
}

