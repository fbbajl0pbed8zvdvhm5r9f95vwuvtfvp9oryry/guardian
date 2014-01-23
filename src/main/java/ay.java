import java.util.List;
import net.minecraft.server.MinecraftServer;

public class ay extends v {
    @Override
    public String c() {
        return "enchant";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.enchant.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu("commands.enchant.usage");
        }

        np var3 = a(var1, var2[0]);
        int var4 = a(var2[1], 0);
        int var5 = 1;
        ado var6 = var3.bG();
        if (var6 == null) {
            throw new co("commands.enchant.noItem");
        }

        agd var7 = agd.c(var4);
        if (var7 == null) {
            throw new cq("commands.enchant.notFound", var4);
        }

        if (!var7.a(var6)) {
            throw new co("commands.enchant.cantEnchant");
        }

        if (var2.length >= 3) {
            var5 = a(var2[2], var7.d(), var7.b());
        }

        if (var6.p()) {
            ei var8 = var6.r();
            if (var8 != null) {
                for (int var9 = 0; var9 < var8.c(); var9++) {
                    short var10 = var8.b(var9).e("id");
                    if (agd.c(var10) != null) {
                        agd var11 = agd.c(var10);
                        if (!var11.a(var7)) {
                            throw new co("commands.enchant.cantCombine", var7.d(var5), var11.d(var8.b(var9).e("lvl")));
                        }
                    }
                }
            }
        }

        var6.a(var7, var5);
        a(var1, "commands.enchant.success");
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

