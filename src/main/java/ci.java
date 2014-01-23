import java.util.List;

public class ci extends v {
    @Override
    public String c() {
        return "testforblock";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.testforblock.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 4) {
            cw var3 = a(var1, var2, 0, false);
            aju var4 = aju.b(var2[3]);
            if (var4 == null) {
                throw new cq("commands.setblock.notFound", var2[3]);
            }

            int var5 = -1;
            if (var2.length >= 5) {
                var5 = a(var2[4], -1, 15);
            }

            ahn var6 = var1.d();
            if (!var6.e(var3)) {
                throw new co("commands.testforblock.outOfWorld");
            }

            ea var7 = new ea();
            boolean var8 = false;
            if (var2.length >= 6 && var4.v()) {
                String var9 = a(var1, var2, 5).c();

                try {
                    ep var10 = es.a(var9);
                    if (!(var10 instanceof ea)) {
                        throw new co("commands.setblock.tagError", "Not a valid tag");
                    }

                    var7 = (ea)var10;
                    var8 = true;
                } catch (er var12) {
                    throw new co("commands.setblock.tagError", var12.getMessage());
                }
            }

            aju var13 = var6.c(var3);
            if (var13 != var4) {
                throw new co("commands.testforblock.failed.tile", var3.n(), var3.o(), var3.p(), var13.F(), var4.F());
            }

            if (var5 > -1) {
                int var14 = var6.g(var3);
                if (var14 != var5) {
                    throw new co("commands.testforblock.failed.data", var3.n(), var3.o(), var3.p(), var14, var5);
                }
            }

            if (var8) {
                app var15 = var6.r(var3);
                if (var15 == null) {
                    throw new co("commands.testforblock.failed.tileEntity", var3.n(), var3.o(), var3.p());
                }

                ea var11 = new ea();
                var15.b(var11);
                if (!a(var7, var11)) {
                    throw new co("commands.testforblock.failed.nbt", var3.n(), var3.o(), var3.p());
                }
            }

            var1.a(new gd("commands.testforblock.success", var3.n(), var3.o(), var3.p()));
        } else {
            throw new cu("commands.testforblock.usage");
        }
    }

    public static boolean a(ep var0, ep var1) {
        if (var0 == var1) {
            return true;
        }

        if (var0 == null) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (!var0.getClass().equals(var1.getClass())) {
            return false;
        }

        if (var0 instanceof ea) {
            ea var2 = (ea)var0;
            ea var3 = (ea)var1;

            for (String var5 : var2.c()) {
                ep var6 = var2.a(var5);
                if (!a(var6, var3.a(var5))) {
                    return false;
                }
            }

            return true;
        } else {
            return var0.equals(var1);
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 4 ? a(var2, aju.c.b()) : null;
    }
}

