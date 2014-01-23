import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bg extends v {
    @Override
    public String c() {
        return "kick";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.kick.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 1) {
            np var3 = MinecraftServer.H().ag().e(var2[0]);
            String var4 = "Kicked by an operator.";
            boolean var5 = false;
            if (var3 == null) {
                throw new cs();
            }

            if (var2.length >= 2) {
                var4 = a(var1, var2, 1).c();
                var5 = true;
            }

            var3.a.c(var4);
            if (var5) {
                a(var1, "commands.kick.success.reason", var3.b_(), var4);
            } else {
                a(var1, "commands.kick.success", var3.b_());
            }
        } else {
            throw new cu("commands.kick.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length >= 1 ? a(var2, MinecraftServer.H().E()) : null;
    }
}

