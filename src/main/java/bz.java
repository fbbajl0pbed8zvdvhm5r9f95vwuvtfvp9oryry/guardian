import net.minecraft.server.MinecraftServer;

public class bz extends v {
    @Override
    public String c() {
        return "setidletimeout";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.setidletimeout.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1) {
            int var3 = a(var2[0], 0);
            MinecraftServer.H().d(var3);
            a(var1, "commands.setidletimeout.success", var3);
        } else {
            throw new cu("commands.setidletimeout.usage");
        }
    }
}

