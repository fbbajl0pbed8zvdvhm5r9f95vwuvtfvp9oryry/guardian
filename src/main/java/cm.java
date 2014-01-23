import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;

public class cm extends v {
    @Override
    public String c() {
        return "weather";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.weather.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1 && var2.length <= 2) {
            int var3 = (300 + new Random().nextInt(600)) * 20;
            if (var2.length >= 2) {
                var3 = a(var2[1], 1, 1000000) * 20;
            }

            nm var4 = MinecraftServer.H().b[0];
            bab var5 = var4.O();
            if ("clear".equalsIgnoreCase(var2[0])) {
                var5.g(0);
                var5.f(0);
                var5.b(false);
                var5.a(false);
                a(var1, "commands.weather.clear");
            } else if ("rain".equalsIgnoreCase(var2[0])) {
                var5.g(var3);
                var5.b(true);
                var5.a(false);
                a(var1, "commands.weather.rain");
            } else {
                if (!"thunder".equalsIgnoreCase(var2[0])) {
                    throw new cu("commands.weather.usage");
                }

                var5.g(var3);
                var5.f(var3);
                var5.b(true);
                var5.a(true);
                a(var1, "commands.weather.thunder");
            }
        } else {
            throw new cu("commands.weather.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, "clear", "rain", "thunder") : null;
    }
}

