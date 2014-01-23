import java.util.List;
import net.minecraft.server.MinecraftServer;

public class ax extends v {
    @Override
    public String c() {
        return "me";
    }

    @Override
    public int a() {
        return 0;
    }

    @Override
    public String c(aa var1) {
        return "commands.me.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0) {
            fv var3 = b(var1, var2, 0, !(var1 instanceof zh));
            MinecraftServer.H().ag().a(new gd("chat.type.emote", var1.c_(), var3));
        } else {
            throw new cu("commands.me.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return a(var2, MinecraftServer.H().E());
    }
}

