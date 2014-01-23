import net.minecraft.server.MinecraftServer;

public class bs extends v {
    @Override
    public String c() {
        return "save-all";
    }

    @Override
    public String c(aa var1) {
        return "commands.save.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.H();
        var1.a(new gd("commands.save.start"));
        if (var3.ag() != null) {
            var3.ag().g();
        }

        try {
            for (int var4 = 0; var4 < var3.b.length; var4++) {
                if (var3.b[var4] != null) {
                    nm var5 = var3.b[var4];
                    boolean var6 = var5.c;
                    var5.c = false;
                    var5.a(true, null);
                    var5.c = var6;
                }
            }

            if (var2.length > 0 && "flush".equals(var2[0])) {
                var1.a(new gd("commands.save.flushStart"));

                for (int var8 = 0; var8 < var3.b.length; var8++) {
                    if (var3.b[var8] != null) {
                        nm var9 = var3.b[var8];
                        boolean var10 = var9.c;
                        var9.c = false;
                        var9.n();
                        var9.c = var10;
                    }
                }

                var1.a(new gd("commands.save.flushEnd"));
            }
        } catch (ahs var7) {
            a(var1, "commands.save.failed", var7.getMessage());
            return;
        }

        a(var1, "commands.save.success");
    }
}

