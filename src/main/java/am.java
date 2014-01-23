import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;

public class am extends v {
    public static final Pattern a = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );

    @Override
    public String c() {
        return "ban-ip";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public boolean a(aa var1) {
        return MinecraftServer.H().ag().f().b() && super.a(var1);
    }

    @Override
    public String c(aa var1) {
        return "commands.banip.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 1) {
            Matcher var3 = a.matcher(var2[0]);
            fv var4 = null;
            if (var2.length >= 2) {
                var4 = a(var1, var2, 1);
            }

            if (var3.matches()) {
                this.a(var1, var2[0], var4 == null ? null : var4.c());
            } else {
                np var5 = MinecraftServer.H().ag().e(var2[0]);
                if (var5 == null) {
                    throw new cs("commands.banip.invalid");
                }

                this.a(var1, var5.v(), var4 == null ? null : var4.c());
            }
        } else {
            throw new cu("commands.banip.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, MinecraftServer.H().E()) : null;
    }

    protected void a(aa var1, String var2, String var3) {
        lb var4 = new lb(var2);
        var4.a(var1.b_());
        if (var3 != null) {
            var4.b(var3);
        }

        MinecraftServer.H().ag().f().a(var4);
        List var5 = MinecraftServer.H().ag().h(var2);
        String[] var6 = new String[var5.size()];
        int var7 = 0;

        for (np var9 : var5) {
            var9.a.c("You have been IP banned.");
            var6[var7++] = var9.b_();
        }

        if (var5.isEmpty()) {
            a(var1, "commands.banip.success", var2);
        } else {
            a(var1, "commands.banip.success.players", var2, a(var6));
        }
    }
}

