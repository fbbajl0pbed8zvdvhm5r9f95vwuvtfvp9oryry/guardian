import net.minecraft.server.MinecraftServer;

public class av extends bc {
    @Override
    public String c() {
        return "defaultgamemode";
    }

    @Override
    public String c(aa var1) {
        return "commands.defaultgamemode.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length > 0) {
            ahv var3 = this.f(var1, var2[0]);
            this.a(var3);
            a(var1, "commands.defaultgamemode.success", new gd("gameMode." + var3.b()));
        } else {
            throw new cu("commands.defaultgamemode.usage");
        }
    }

    protected void a(ahv var1) {
        MinecraftServer var2 = MinecraftServer.H();
        var2.a(var1);
        if (var2.ao()) {
            for (np var4 : MinecraftServer.H().ag().a) {
                var4.a(var1);
                var4.R = 0.0F;
            }
        }
    }
}

