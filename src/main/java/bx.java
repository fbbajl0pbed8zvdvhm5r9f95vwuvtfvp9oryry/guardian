import java.util.List;

public class bx extends v {
    @Override
    public String c() {
        return "setblock";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.setblock.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 4) {
            cw var3 = a(var1, var2, 0, false);
            aju var4 = v.e(var1, var2[3]);
            int var5 = 0;
            if (var2.length >= 5) {
                var5 = a(var2[4], 0, 15);
            }

            ahn var6 = var1.d();
            if (!var6.e(var3)) {
                throw new co("commands.setblock.outOfWorld");
            }

            ea var7 = new ea();
            boolean var8 = false;
            if (var2.length >= 7 && var4.v()) {
                String var9 = a(var1, var2, 6).c();

                try {
                    ep var10 = es.a(var9);
                    if (!(var10 instanceof ea)) {
                        throw new co("commands.setblock.tagError", "Not a valid tag");
                    }

                    var7 = (ea)var10;
                    var8 = true;
                } catch (er var11) {
                    throw new co("commands.setblock.tagError", var11.getMessage());
                }
            }

            if (var2.length >= 6) {
                if (var2[5].equals("destroy")) {
                    var6.a(var3, true);
                } else if (var2[5].equals("keep") && !var6.d(var3)) {
                    throw new co("commands.setblock.noChange");
                }
            }

            app var12 = var6.r(var3);
            if (var12 != null) {
                var6.s(var3);
                var6.d(var3, ajz.a, 0, 4);
            }

            if (!var6.d(var3, var4, var5, 3)) {
                throw new co("commands.setblock.noChange");
            }

            if (var8) {
                app var13 = var6.r(var3);
                if (var13 != null) {
                    var7.a("x", var3.n());
                    var7.a("y", var3.o());
                    var7.a("z", var3.p());
                    var13.a(var7);
                }
            }

            a(var1, "commands.setblock.success");
        } else {
            throw new cu("commands.setblock.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 4) {
            return a(var2, aju.c.b());
        } else {
            return var2.length == 6 ? a(var2, "replace", "destroy", "keep") : null;
        }
    }
}

