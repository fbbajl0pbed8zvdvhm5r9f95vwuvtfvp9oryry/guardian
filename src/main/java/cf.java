import java.util.List;

public class cf extends v {
    @Override
    public String c() {
        return "summon";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.summon.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1) {
            String var3 = var2[0];
            cw var4 = var1.e_();
            double var5 = var4.n() + 0.5;
            double var7 = var4.o();
            double var9 = var4.p() + 0.5;
            if (var2.length >= 4) {
                var5 = b(var5, var2[1], true);
                var7 = b(var7, var2[2], false);
                var9 = b(var9, var2[3], true);
                var4 = new cw(var5, var7, var9);
            }

            ahn var11 = var1.d();
            if (!var11.e(var4)) {
                a(var1, "commands.summon.outOfWorld");
            } else {
                ea var12 = new ea();
                boolean var13 = false;
                if (var2.length >= 5) {
                    fv var14 = a(var1, var2, 4);

                    try {
                        ep var15 = es.a(var14.c());
                        if (!(var15 instanceof ea)) {
                            a(var1, "commands.summon.tagError", "Not a valid tag");
                            return;
                        }

                        var12 = (ea)var15;
                        var13 = true;
                    } catch (er var18) {
                        a(var1, "commands.summon.tagError", var18.getMessage());
                        return;
                    }
                }

                var12.a("id", var3);
                ru var19 = sc.a(var12, var11);
                if (var19 != null) {
                    var19.b(var5, var7, var9, var19.y, var19.z);
                    if (!var13 && var19 instanceof ss) {
                        ((ss)var19).a((su)null);
                    }

                    var11.d(var19);
                    ru var20 = var19;

                    for (ea var16 = var12; var16.b("Riding", 10); var16 = var16.m("Riding")) {
                        ru var17 = sc.a(var16.m("Riding"), var11);
                        if (var17 != null) {
                            var17.b(var5, var7, var9, var17.y, var17.z);
                            var11.d(var17);
                            var20.a(var17);
                        }

                        var20 = var17;
                    }

                    a(var1, "commands.summon.success");
                } else {
                    a(var1, "commands.summon.failed");
                }
            }
        } else {
            throw new cu("commands.summon.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, this.d()) : null;
    }

    protected String[] d() {
        return sc.b().toArray(new String[0]);
    }
}

