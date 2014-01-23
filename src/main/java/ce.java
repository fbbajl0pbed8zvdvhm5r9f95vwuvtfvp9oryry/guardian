import net.minecraft.server.MinecraftServer;

public class ce extends v {
    @Override
    public String c() {
        return "stop";
    }

    @Override
    public String c(aa var1) {
        return "commands.stop.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        a(var1, "commands.stop.start");
        MinecraftServer.H().r();
    }
}

