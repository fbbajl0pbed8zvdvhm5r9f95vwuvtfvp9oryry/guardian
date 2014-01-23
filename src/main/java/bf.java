import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;

public class bf extends v {
    @Override
    public String c() {
        return "help";
    }

    @Override
    public int a() {
        return 0;
    }

    @Override
    public String c(aa var1) {
        return "commands.help.usage";
    }

    @Override
    public List b() {
        return Arrays.asList("?");
    }

    @Override
    public void b(aa var1, String[] var2) {
        List var3 = this.d(var1);
        byte var4 = 7;
        int var5 = (var3.size() - 1) / var4;
        int var6 = 0;

        try {
            var6 = var2.length == 0 ? 0 : a(var2[0], 1, var5 + 1) - 1;
        } catch (cq var12) {
            Map var8 = this.d();
            y var9 = (y)var8.get(var2[0]);
            if (var9 != null) {
                throw new cu(var9.c(var1));
            }

            if (py.a(var2[0], -1) != -1) {
                throw var12;
            }

            throw new ct();
        }

        int var7 = Math.min((var6 + 1) * var4, var3.size());
        gd var14 = new gd("commands.help.header", var6 + 1, var5 + 1);
        var14.b().a(a.c);
        var1.a(var14);

        for (int var15 = var6 * var4; var15 < var7; var15++) {
            y var10 = (y)var3.get(var15);
            gd var11 = new gd(var10.c(var1));
            var11.b().a(new ft(fu.e, "/" + var10.c() + " "));
            var1.a(var11);
        }

        if (var6 == 0 && var1 instanceof zh) {
            gd var16 = new gd("commands.help.footer");
            var16.b().a(a.k);
            var1.a(var16);
        }
    }

    protected List d(aa var1) {
        List var2 = MinecraftServer.H().I().a(var1);
        Collections.sort(var2);
        return var2;
    }

    protected Map d() {
        return MinecraftServer.H().I().a();
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, this.d().keySet().toArray(new String[0])) : null;
    }
}

