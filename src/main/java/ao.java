public class ao extends v {
    @Override
    public String c() {
        return "blockdata";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.blockdata.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 4) {
            cw var3 = a(var1, var2, 0, false);
            ahn var4 = var1.d();
            if (!var4.e(var3)) {
                throw new co("commands.blockdata.outOfWorld");
            }

            app var5 = var4.r(var3);
            ea var6 = new ea();
            if (var5 == null) {
                throw new co("commands.blockdata.notValid");
            }

            var5.b(var6);
            ea var7 = (ea)var6.b();

            ea var8;
            try {
                ep var9 = es.a(a(var1, var2, 3).c());
                if (!(var9 instanceof ea)) {
                    throw new co("commands.blockdata.tagError", "Not a valid tag");
                }

                var8 = (ea)var9;
            } catch (er var10) {
                throw new co("commands.blockdata.tagError", var10.getMessage());
            }

            var6.a(var8);
            var6.a("x", var3.n());
            var6.a("y", var3.o());
            var6.a("z", var3.p());
            if (var6.equals(var7)) {
                throw new co("commands.blockdata.failed");
            }

            var5.a(var6);
            var5.f();
            var4.i(var3);
            a(var1, "commands.blockdata.success", var6.toString());
        } else {
            throw new cu("commands.blockdata.usage");
        }
    }
}

