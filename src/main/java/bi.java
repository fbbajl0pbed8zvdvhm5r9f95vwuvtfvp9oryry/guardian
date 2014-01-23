import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bi extends v {
    @Override
    public String c() {
        return "banlist";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public boolean a(aa var1) {
        return (MinecraftServer.H().ag().f().b() || MinecraftServer.H().ag().e().b()) && super.a(var1);
    }

    @Override
    public String c(aa var1) {
        return "commands.banlist.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1 && var2[0].equalsIgnoreCase("ips")) {
            var1.a(new gd("commands.banlist.ips", MinecraftServer.H().ag().f().c().size()));
            var1.a(new gc(a(MinecraftServer.H().ag().f().c().keySet().toArray())));
        } else {
            var1.a(new gd("commands.banlist.players", MinecraftServer.H().ag().e().c().size()));
            var1.a(new gc(a(MinecraftServer.H().ag().e().c().keySet().toArray())));
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, "players", "ips") : null;
    }
}

