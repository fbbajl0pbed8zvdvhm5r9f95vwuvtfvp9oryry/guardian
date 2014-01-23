import java.util.List;
import net.minecraft.server.MinecraftServer;

public class ap extends v {
    @Override
    public String c() {
        return "say";
    }

    @Override
    public int a() {
        return 1;
    }

    @Override
    public String c(aa var1) {
        return "commands.say.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 0) {
            fv var3 = b(var1, var2, 0, true);
            MinecraftServer.H().ag().a(new gd("chat.type.announcement", var1.b_(), var3));
        } else {
            throw new cu("commands.say.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length >= 1 ? a(var2, MinecraftServer.H().E()) : null;
    }
}

