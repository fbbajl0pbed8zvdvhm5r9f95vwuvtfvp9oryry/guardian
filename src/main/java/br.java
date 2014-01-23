import net.minecraft.server.MinecraftServer;

public class br extends v {
    @Override
    public String c() {
        return "publish";
    }

    @Override
    public String c(aa var1) {
        return "commands.publish.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        String var3 = MinecraftServer.H().a(ahv.b, false);
        if (var3 != null) {
            a(var1, "commands.publish.started", var3);
        } else {
            a(var1, "commands.publish.failed");
        }
    }
}

