import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bc extends v {
    @Override
    public String c() {
        return "gamemode";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.gamemode.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0) {
            ahv var3 = this.f(var1, var2[0]);
            np var4 = var2.length >= 2 ? a(var1, var2[1]) : b(var1);
            var4.a(var3);
            var4.R = 0.0F;
            gd var5 = new gd("gameMode." + var3.b());
            if (var4 != var1) {
                a(var1, 1, "commands.gamemode.success.other", var4.b_(), var5);
            } else {
                a(var1, 1, "commands.gamemode.success.self", var5);
            }
        } else {
            throw new cu("commands.gamemode.usage");
        }
    }

    protected ahv f(aa var1, String var2) {
        if (var2.equalsIgnoreCase(ahv.b.b()) || var2.equalsIgnoreCase("s")) {
            return ahv.b;
        } else if (var2.equalsIgnoreCase(ahv.c.b()) || var2.equalsIgnoreCase("c")) {
            return ahv.c;
        } else {
            return !var2.equalsIgnoreCase(ahv.d.b()) && !var2.equalsIgnoreCase("a") ? ahu.a(a(var2, 0, ahv.values().length - 2)) : ahv.d;
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, "survival", "creative", "adventure");
        } else {
            return var2.length == 2 ? a(var2, this.d()) : null;
        }
    }

    protected String[] d() {
        return MinecraftServer.H().E();
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 1;
    }
}

