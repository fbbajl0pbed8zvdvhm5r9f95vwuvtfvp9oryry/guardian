import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ph {
    protected final Map a = Maps.newHashMap();

    public boolean a(os var1) {
        return this.a((oy)var1) > 0;
    }

    public boolean b(os var1) {
        return var1.c == null || this.a(var1.c);
    }

    @Environment(EnvType.CLIENT)
    public int c(os var1) {
        if (this.a(var1)) {
            return 0;
        }

        int var2 = 0;

        for (os var3 = var1.c; var3 != null && !this.a(var3); var2++) {
            var3 = var3.c;
        }

        return var2;
    }

    public void b(zh var1, oy var2, int var3) {
        if (!var2.d() || this.b((os)var2)) {
            this.a(var1, var2, this.a(var2) + var3);
        }
    }

    public void a(zh var1, oy var2, int var3) {
        pe var4 = (pe)this.a.get(var2);
        if (var4 == null) {
            var4 = new pe();
            this.a.put(var2, var4);
        }

        var4.a(var3);
    }

    public int a(oy var1) {
        pe var2 = (pe)this.a.get(var1);
        return var2 == null ? 0 : var2.a();
    }

    public pf b(oy var1) {
        pe var2 = (pe)this.a.get(var1);
        return var2 != null ? var2.b() : null;
    }

    public pf a(oy var1, pf var2) {
        pe var3 = (pe)this.a.get(var1);
        if (var3 == null) {
            var3 = new pe();
            this.a.put(var1, var3);
        }

        var3.a(var2);
        return var2;
    }
}

