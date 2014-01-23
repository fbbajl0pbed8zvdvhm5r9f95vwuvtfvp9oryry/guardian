import net.minecraft.server.MinecraftServer;

public class cl extends v {
    @Override
    public String c() {
        return "toggledownfall";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.downfall.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        this.d();
        a(var1, "commands.downfall.success");
    }

    protected void d() {
        bab var1 = MinecraftServer.H().b[0].O();
        var1.b(!var1.p());
    }
}

