import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bo extends v {
    @Override
    public String c() {
        return "pardon";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.unban.usage";
    }

    @Override
    public boolean a(aa var1) {
        return MinecraftServer.H().ag().e().b() && super.a(var1);
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.H().ag().e().b(var2[0]);
            a(var1, "commands.unban.success", var2[0]);
        } else {
            throw new cu("commands.unban.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, MinecraftServer.H().ag().e().c().keySet()) : null;
    }
}

