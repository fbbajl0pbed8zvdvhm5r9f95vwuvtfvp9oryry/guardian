import java.util.EnumSet;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class cg extends v {
    @Override
    public String c() {
        return "tp";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.tp.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 1) {
            throw new cu("commands.tp.usage");
        }

        byte var4 = 0;
        ru var3;
        if (var2.length != 2 && var2.length != 4 && var2.length != 6) {
            var3 = b(var1);
        } else {
            var3 = b(var1, var2[0]);
            var4 = 1;
        }

        if (var2.length >= 3) {
            if (var3.o != null) {
                int var5 = var4;
                w var6 = a(var3.s, var2[var5++], true);
                w var7 = a(var3.t, var2[var5++], 0, 0, false);
                w var8 = a(var3.u, var2[var5++], true);
                w var9 = a(var3.y, var2.length > var5 ? var2[var5++] : "~", false);
                w var10 = a(var3.z, var2.length > var5 ? var2[var5++] : "~", false);
                if (var3 instanceof np) {
                    EnumSet var19 = EnumSet.noneOf(gh.class);
                    if (var6.c()) {
                        var19.add(gh.a);
                    }

                    if (var7.c()) {
                        var19.add(gh.b);
                    }

                    if (var8.c()) {
                        var19.add(gh.c);
                    }

                    if (var10.c()) {
                        var19.add(gh.e);
                    }

                    if (var9.c()) {
                        var19.add(gh.d);
                    }

                    float var20 = (float)var9.b();
                    if (!var9.c()) {
                        var20 = py.g(var20);
                    }

                    float var13 = (float)var10.b();
                    if (!var10.c()) {
                        var13 = py.g(var13);
                    }

                    if (var13 > 90.0F || var13 < -90.0F) {
                        var13 = py.g(180.0F - var13);
                        var20 = py.g(var20 + 180.0F);
                    }

                    var3.a((ru)null);
                    ((np)var3).a.a(var6.b(), var7.b(), var8.b(), var20, var13, var19);
                } else {
                    float var11 = (float)py.g(var9.a());
                    float var12 = (float)py.g(var10.a());
                    if (var12 > 90.0F || var12 < -90.0F) {
                        var12 = py.g(180.0F - var12);
                        var11 = py.g(var11 + 180.0F);
                    }

                    var3.b(var6.a(), var7.a(), var8.a(), var11, var12);
                }

                a(var1, "commands.tp.success.coordinates", var3.b_(), var6.a(), var7.a(), var8.a());
            }
        } else if (var2.length == 1 || var2.length == 2) {
            ru var18 = b(var1, var2[var2.length - 1]);
            if (var18.o != var3.o) {
                a(var1, "commands.tp.notSameDimension");
                return;
            }

            var3.a((ru)null);
            if (var3 instanceof np) {
                ((np)var3).a.a(var18.s, var18.t, var18.u, var18.y, var18.z);
            } else {
                var3.b(var18.s, var18.t, var18.u, var18.y, var18.z);
            }

            a(var1, "commands.tp.success", var3.b_(), var18.b_());
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : a(var2, MinecraftServer.H().E());
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

