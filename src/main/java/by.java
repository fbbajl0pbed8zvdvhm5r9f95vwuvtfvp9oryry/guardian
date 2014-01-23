import net.minecraft.server.MinecraftServer;

public class by extends v {
    @Override
    public String c() {
        return "setworldspawn";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        cw var3;
        if (var2.length == 0) {
            var3 = b(var1).e_();
        } else {
            if (var2.length != 3 || var1.d() == null) {
                throw new cu("commands.setworldspawn.usage");
            }

            var3 = a(var1, var2, 0, true);
        }

        var1.d().A(var3);
        MinecraftServer.H().ag().a(new iu(var3));
        a(var1, "commands.setworldspawn.success", var3.n(), var3.o(), var3.p());
    }
}

