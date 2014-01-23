import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aew extends adm {
    public aew() {
        this.e(1);
    }

    public static boolean a(ea var0) {
        if (!aev.a(var0)) {
            return false;
        }

        if (!var0.b("title", 8)) {
            return false;
        }

        String var1 = var0.j("title");
        return var1 == null || var1.length() > 16 ? false : var0.b("author", 8);
    }

    @Override
    public String n(ado var1) {
        if (var1.p()) {
            ea var2 = var1.q();
            String var3 = var2.j("title");
            if (!qe.b(var3)) {
                return var3;
            }
        }

        return super.n(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        if (var1.p()) {
            ea var5 = var1.q();
            String var6 = var5.j("author");
            if (!qe.b(var6)) {
                var3.add(a.h + dw.a("book.byAuthor", var6));
            }
        }
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        var3.b(var1);
        return var1;
    }

    @Override
    public boolean s() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean e(ado var1) {
        return true;
    }
}

