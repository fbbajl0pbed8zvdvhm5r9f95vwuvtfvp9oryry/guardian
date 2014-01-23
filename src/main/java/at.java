import java.util.List;
import net.minecraft.server.MinecraftServer;

public class at extends v {
    @Override
    public String c() {
        return "deop";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.deop.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.H().ag().b(var2[0]);
            a(var1, "commands.deop.success", var2[0]);
        } else {
            throw new cu("commands.deop.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, MinecraftServer.H().ag().i()) : null;
    }
}

