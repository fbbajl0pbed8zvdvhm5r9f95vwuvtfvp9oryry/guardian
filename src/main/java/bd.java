import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bd extends v {
    @Override
    public String c() {
        return "gamerule";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.gamerule.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 2) {
            String var7 = var2[0];
            String var8 = var2[1];
            ahk var9 = this.d();
            if (var9.e(var7)) {
                var9.b(var7, var8);
                a(var1, "commands.gamerule.success");
            } else {
                a(var1, "commands.gamerule.norule", var7);
            }
        } else if (var2.length == 1) {
            String var6 = var2[0];
            ahk var4 = this.d();
            if (var4.e(var6)) {
                String var5 = var4.a(var6);
                var1.a(new gc(var6).a(" = ").a(var5));
            } else {
                a(var1, "commands.gamerule.norule", var6);
            }
        } else if (var2.length == 0) {
            ahk var3 = this.d();
            var1.a(new gc(a(var3.b())));
        } else {
            throw new cu("commands.gamerule.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, this.d().b());
        } else {
            return var2.length == 2 ? a(var2, "true", "false") : null;
        }
    }

    private ahk d() {
        return MinecraftServer.H().a(0).P();
    }
}

