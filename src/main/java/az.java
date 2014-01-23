import java.util.List;
import net.minecraft.server.MinecraftServer;

public class az extends v {
    @Override
    public String c() {
        return "xp";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.xp.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length <= 0) {
            throw new cu("commands.xp.usage");
        }

        String var4 = var2[0];
        boolean var5 = var4.endsWith("l") || var4.endsWith("L");
        if (var5 && var4.length() > 1) {
            var4 = var4.substring(0, var4.length() - 1);
        }

        int var6 = a(var4);
        boolean var7 = var6 < 0;
        if (var7) {
            var6 *= -1;
        }

        np var3;
        if (var2.length > 1) {
            var3 = a(var1, var2[1]);
        } else {
            var3 = b(var1);
        }

        if (var5) {
            if (var7) {
                var3.a(-var6);
                a(var1, "commands.xp.success.negative.levels", var6, var3.b_());
            } else {
                var3.a(var6);
                a(var1, "commands.xp.success.levels", var6, var3.b_());
            }
        } else {
            if (var7) {
                throw new cu("commands.xp.failure.widthdrawXp");
            }

            var3.v(var6);
            a(var1, "commands.xp.success", var6, var3.b_());
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 2 ? a(var2, this.d()) : null;
    }

    protected String[] d() {
        return MinecraftServer.H().E();
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 1;
    }
}

