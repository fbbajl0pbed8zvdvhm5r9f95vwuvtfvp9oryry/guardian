import net.minecraft.server.MinecraftServer;

public class bj extends v {
    @Override
    public String c() {
        return "list";
    }

    @Override
    public int a() {
        return 0;
    }

    @Override
    public String c(aa var1) {
        return "commands.players.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        var1.a(new gd("commands.players.list", MinecraftServer.H().C(), MinecraftServer.H().D()));
        var1.a(new gc(MinecraftServer.H().ag().c()));
    }
}

