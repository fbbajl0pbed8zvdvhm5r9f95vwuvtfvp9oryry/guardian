public class cj extends v {
    @Override
    public String c() {
        return "testfor";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.testfor.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1 && var2.length <= 2) {
            ru var3 = b(var1, var2[0]);
            ea var4 = null;
            if (var2.length >= 2) {
                try {
                    ep var5 = es.a(var2[1]);
                    if (!(var5 instanceof ea)) {
                        throw new co("commands.testfor.tagError", "Not a valid tag");
                    }

                    var4 = (ea)var5;
                } catch (er var6) {
                    throw new co("commands.testfor.tagError", var6.getMessage());
                }
            }

            if (var4 != null) {
                ea var7 = new ea();
                var3.e(var7);
                if (!ci.a(var4, var7)) {
                    throw new co("commands.testfor.failure", var3.b_());
                }
            }

            a(var1, "commands.testfor.success", var3.b_());
        } else {
            throw new cu("commands.testfor.usage");
        }
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

