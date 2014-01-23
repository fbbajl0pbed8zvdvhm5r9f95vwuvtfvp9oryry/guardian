import java.util.List;
import net.minecraft.server.MinecraftServer;

public class aq extends v {
    @Override
    public String c() {
        return "clear";
    }

    @Override
    public String c(aa var1) {
        return "commands.clear.usage";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public void b(aa var1, String[] var2) {
        np var3 = var2.length == 0 ? b(var1) : a(var1, var2[0]);
        adm var4 = var2.length >= 2 ? d(var1, var2[1]) : null;
        int var5 = var2.length >= 3 ? a(var2[2], 0) : -1;
        int var6 = var2.length >= 4 ? a(var2[3], -1) : -1;
        ea var7 = null;
        if (var2.length >= 5) {
            try {
                ep var8 = es.a(var2[4]);
                if (!(var8 instanceof ea)) {
                    throw new co("commands.clear.tagError", "Not a valid tag");
                }

                var7 = (ea)var8;
            } catch (er var9) {
                throw new co("commands.clear.tagError", var9.getMessage());
            }
        }

        if (var2.length >= 2 && var4 == null) {
            throw new co("commands.clear.failure", var3.b_());
        }

        int var10 = var3.bm.a(var4, var5, var6, var7);
        var3.bn.b();
        if (!var3.bE.d) {
            var3.o();
        }

        if (var10 == 0) {
            throw new co("commands.clear.failure", var3.b_());
        }

        if (var6 == 0) {
            var1.a(new gd("commands.clear.testing", var3.b_(), var10));
        } else {
            a(var1, "commands.clear.success", var3.b_(), var10);
        }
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

