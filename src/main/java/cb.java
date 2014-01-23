import net.minecraft.server.MinecraftServer;

public class cb extends v {
    @Override
    public boolean a(aa var1) {
        return MinecraftServer.H().M() || super.a(var1);
    }

    @Override
    public String c() {
        return "seed";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.seed.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        ahn var3 = var1 instanceof zh ? ((zh)var1).o : MinecraftServer.H().a(0);
        var1.a(new gd("commands.seed.success", var3.I()));
    }
}

