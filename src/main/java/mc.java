import net.minecraft.server.MinecraftServer;

public class mc extends Thread {
    public mc(MinecraftServer var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        this.a.run();
    }
}

