import net.minecraft.server.MinecraftServer;

public class bt extends v {
    @Override
    public String c() {
        return "save-off";
    }

    @Override
    public String c(aa var1) {
        return "commands.save-off.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.H();
        boolean var4 = false;

        for (int var5 = 0; var5 < var3.b.length; var5++) {
            if (var3.b[var5] != null) {
                nm var6 = var3.b[var5];
                if (!var6.c) {
                    var6.c = true;
                    var4 = true;
                }
            }
        }

        if (var4) {
            a(var1, "commands.save.disabled");
        } else {
            throw new co("commands.save-off.alreadyOff");
        }
    }
}

