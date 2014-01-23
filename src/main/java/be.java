import java.util.List;
import net.minecraft.server.MinecraftServer;

public class be extends v {
    @Override
    public String c() {
        return "give";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.give.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu("commands.give.usage");
        }

        np var3 = a(var1, var2[0]);
        adm var4 = d(var1, var2[1]);
        int var5 = 1;
        int var6 = 0;
        if (var2.length >= 3) {
            var5 = a(var2[2], 1, 64);
        }

        if (var2.length >= 4) {
            var6 = a(var2[3]);
        }

        ado var7 = new ado(var4, var5, var6);
        if (var2.length >= 5) {
            String var8 = a(var1, var2, 4).c();

            try {
                ep var9 = es.a(var8);
                if (!(var9 instanceof ea)) {
                    a(var1, "commands.give.tagError", "Not a valid tag");
                    return;
                }

                var7.d((ea)var9);
            } catch (er var10) {
                a(var1, "commands.give.tagError", var10.getMessage());
                return;
            }
        }

        xj var11 = var3.a(var7, false);
        var11.l();
        var11.a(var3.b_());
        a(var1, "commands.give.success", var7.E(), var5, var3.b_());
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, this.d());
        } else {
            return var2.length == 2 ? a(var2, adm.e.b()) : null;
        }
    }

    protected String[] d() {
        return MinecraftServer.H().E();
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

