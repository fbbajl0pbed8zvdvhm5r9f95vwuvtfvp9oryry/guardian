import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public class ma implements qb {
    private long b;

    public ma(MinecraftServer var1) {
        this.a = var1;
        this.b = MinecraftServer.aq();
    }

    @Override
    public void a(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void b(String var1) {
    }

    @Override
    public void a(int var1) {
        if (MinecraftServer.aq() - this.b >= 1000L) {
            this.b = MinecraftServer.aq();
            MinecraftServer.aw().info("Converting... " + var1 + "%");
        }
    }

    @Override
    public void c(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a() {
    }
}

