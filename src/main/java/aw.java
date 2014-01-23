import java.util.List;
import net.minecraft.server.MinecraftServer;

public class aw extends v {
    @Override
    public String c() {
        return "effect";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.effect.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu("commands.effect.usage");
        }

        sr var3 = (sr)a(var1, var2[0], sr.class);
        if (var2[1].equals("clear")) {
            if (var3.aS().isEmpty()) {
                throw new co("commands.effect.failure.notActive.all", var3.b_());
            }

            var3.aR();
            a(var1, "commands.effect.success.removed.all", var3.b_());
        } else {
            int var4 = a(var2[1], 1);
            int var5 = 600;
            int var6 = 30;
            int var7 = 0;
            if (var4 < 0 || var4 >= rp.a.length || rp.a[var4] == null) {
                throw new cq("commands.effect.notFound", var4);
            }

            if (var2.length >= 3) {
                var6 = a(var2[2], 0, 1000000);
                if (rp.a[var4].b()) {
                    var5 = var6;
                } else {
                    var5 = var6 * 20;
                }
            } else if (rp.a[var4].b()) {
                var5 = 1;
            }

            if (var2.length >= 4) {
                var7 = a(var2[3], 0, 255);
            }

            if (var6 == 0) {
                if (!var3.k(var4)) {
                    throw new co("commands.effect.failure.notActive", new gd(rp.a[var4].a()), var3.b_());
                }

                var3.m(var4);
                a(var1, "commands.effect.success.removed", new gd(rp.a[var4].a()), var3.b_());
            } else {
                rq var8 = new rq(var4, var5, var7);
                var3.c(var8);
                a(var1, "commands.effect.success", new gd(var8.f()), var4, var7, var3.b_(), var6);
            }
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, this.d()) : null;
    }

    protected String[] d() {
        return MinecraftServer.H().E();
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

