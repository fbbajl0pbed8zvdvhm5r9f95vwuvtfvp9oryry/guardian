import java.util.Arrays;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bk extends v {
    @Override
    public List b() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String c() {
        return "tell";
    }

    @Override
    public int a() {
        return 0;
    }

    @Override
    public String c(aa var1) {
        return "commands.message.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu("commands.message.usage");
        }

        np var3 = a(var1, var2[0]);
        if (var3 == var1) {
            throw new cs("commands.message.sameTarget");
        }

        fv var4 = b(var1, var2, 1, !(var1 instanceof zh));
        gd var5 = new gd("commands.message.display.incoming", var1.c_(), var4.f());
        gd var6 = new gd("commands.message.display.outgoing", var3.c_(), var4.f());
        var5.b().a(a.h).b(true);
        var6.b().a(a.h).b(true);
        var3.a(var5);
        var1.a(var6);
    }

    @Override
    public List a(aa var1, String[] var2) {
        return a(var2, MinecraftServer.H().E());
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

