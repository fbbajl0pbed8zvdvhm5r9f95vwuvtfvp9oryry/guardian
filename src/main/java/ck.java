import java.util.List;
import net.minecraft.server.MinecraftServer;

public class ck extends v {
    @Override
    public String c() {
        return "time";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.time.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 1) {
            if (var2[0].equals("set")) {
                int var4;
                if (var2[1].equals("day")) {
                    var4 = 1000;
                } else if (var2[1].equals("night")) {
                    var4 = 13000;
                } else {
                    var4 = a(var2[1], 0);
                }

                this.a(var1, var4);
                a(var1, "commands.time.set", var4);
                return;
            }

            if (var2[0].equals("add")) {
                int var3 = a(var2[1], 0);
                this.b(var1, var3);
                a(var1, "commands.time.added", var3);
                return;
            }
        }

        throw new cu("commands.time.usage");
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, "set", "add");
        } else {
            return var2.length == 2 && var2[0].equals("set") ? a(var2, "day", "night") : null;
        }
    }

    protected void a(aa var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.H().b.length; var3++) {
            MinecraftServer.H().b[var3].b((long)var2);
        }
    }

    protected void b(aa var1, int var2) {
        for (int var3 = 0; var3 < MinecraftServer.H().b.length; var3++) {
            nm var4 = MinecraftServer.H().b[var3];
            var4.b(var4.K() + var2);
        }
    }
}

