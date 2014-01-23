import java.util.List;
import net.minecraft.server.MinecraftServer;

public class an extends v {
    @Override
    public String c() {
        return "ban";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.ban.usage";
    }

    @Override
    public boolean a(aa var1) {
        return MinecraftServer.H().ag().e().b() && super.a(var1);
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            np var3 = MinecraftServer.H().ag().e(var2[0]);
            lb var4 = new lb(var2[0]);
            var4.a(var1.b_());
            if (var2.length >= 2) {
                var4.b(a(var1, var2, 1).c());
            }

            MinecraftServer.H().ag().e().a(var4);
            if (var3 != null) {
                var3.a.c("You are banned from this server.");
            }

            a(var1, "commands.ban.success", var2[0]);
        } else {
            throw new cu("commands.ban.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length >= 1 ? a(var2, MinecraftServer.H().E()) : null;
    }
}

