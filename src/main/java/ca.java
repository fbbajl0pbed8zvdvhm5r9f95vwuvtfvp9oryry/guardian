import java.util.List;
import net.minecraft.server.MinecraftServer;

public class ca extends v {
    @Override
    public String c() {
        return "spawnpoint";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.spawnpoint.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        np var3 = var2.length == 0 ? b(var1) : a(var1, var2[0]);
        if (var2.length == 4) {
            if (var3.o != null) {
                cw var4 = a(var1, var2, 1, true);
                var3.a(var4, true);
                a(var1, "commands.spawnpoint.success", var3.b_(), var4.n(), var4.o(), var4.p());
            }
        } else {
            if (var2.length > 1) {
                throw new cu("commands.spawnpoint.usage");
            }

            cw var5 = var3.e_();
            var3.a(var5, true);
            a(var1, "commands.spawnpoint.success", var3.b_(), var5.n(), var5.o(), var5.p());
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length != 1 && var2.length != 2 ? null : a(var2, MinecraftServer.H().E());
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

