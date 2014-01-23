import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class add extends adm {
    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (!var3.C) {
            zp var9 = new zp(var3, var4.n() + var6, var4.o() + var7, var4.p() + var8, var1);
            var3.d(var9);
            if (!var2.bE.d) {
                var1.b--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        if (var1.p()) {
            ea var5 = var1.q().m("Fireworks");
            if (var5 != null) {
                if (var5.b("Flight", 99)) {
                    var3.add(dw.a("item.fireworks.flight") + " " + var5.d("Flight"));
                }

                ei var6 = var5.c("Explosions", 10);
                if (var6 != null && var6.c() > 0) {
                    for (int var7 = 0; var7 < var6.c(); var7++) {
                        ea var8 = var6.b(var7);
                        ArrayList var9 = Lists.newArrayList();
                        adc.a(var8, var9);
                        if (var9.size() > 0) {
                            for (int var10 = 1; var10 < var9.size(); var10++) {
                                var9.set(var10, "  " + (String)var9.get(var10));
                            }

                            var3.addAll(var9);
                        }
                    }
                }
            }
        }
    }
}

