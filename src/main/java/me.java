import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class me implements Callable {
    public me(MinecraftServer var1) {
        this.a = var1;
    }

    public String a() {
        return MinecraftServer.a(this.a).k() + " / " + MinecraftServer.a(this.a).l() + "; " + MinecraftServer.a(this.a).a;
    }
}

