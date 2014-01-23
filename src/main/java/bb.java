import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bb extends v {
    @Override
    public String c() {
        return "difficulty";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.difficulty.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0) {
            qs var3 = this.f(var1, var2[0]);
            MinecraftServer.H().a(var3);
            a(var1, "commands.difficulty.success", new gd(var3.b()));
        } else {
            throw new cu("commands.difficulty.usage");
        }
    }

    protected qs f(aa var1, String var2) {
        if (var2.equalsIgnoreCase("peaceful") || var2.equalsIgnoreCase("p")) {
            return qs.a;
        } else if (var2.equalsIgnoreCase("easy") || var2.equalsIgnoreCase("e")) {
            return qs.b;
        } else if (var2.equalsIgnoreCase("normal") || var2.equalsIgnoreCase("n")) {
            return qs.c;
        } else {
            return !var2.equalsIgnoreCase("hard") && !var2.equalsIgnoreCase("h") ? qs.a(a(var2, 0, 3)) : qs.d;
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

