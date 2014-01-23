import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class md implements Callable {
    public md(MinecraftServer var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.a.a ? this.a.a.c() : "N/A (disabled)";
    }
}

