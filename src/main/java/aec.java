import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aec extends adm {
    private static final Map b = Maps.newHashMap();
    public final String a;

    protected aec(String var1) {
        this.a = var1;
        this.h = 1;
        this.a(ace.f);
        b.put(var1, this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.k;
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var3.c(var4) != ajz.aI || var3.g(var4) != 0) {
            return false;
        }

        if (var3.C) {
            return true;
        }

        ((amh)ajz.aI).b(var3, var4, var1);
        var3.a(null, 1005, var4, adm.b(this));
        var1.b--;
        return true;
    }

    @Override
    public aeb f(ado var1) {
        return aeb.c;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        var3.add(this.i());
    }

    @Environment(EnvType.CLIENT)
    public String i() {
        return dw.a("item.record." + this.a + ".desc");
    }

    @Environment(EnvType.CLIENT)
    public static aec b(String var0) {
        return (aec)b.get(var0);
    }
}

