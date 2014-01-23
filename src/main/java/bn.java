import java.util.List;
import java.util.regex.Matcher;
import net.minecraft.server.MinecraftServer;

public class bn extends v {
    @Override
    public String c() {
        return "pardon-ip";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public boolean a(aa var1) {
        return MinecraftServer.H().ag().f().b() && super.a(var1);
    }

    @Override
    public String c(aa var1) {
        return "commands.unbanip.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 1) {
            Matcher var3 = am.a.matcher(var2[0]);
            if (var3.matches()) {
                MinecraftServer.H().ag().f().b(var2[0]);
                a(var1, "commands.unbanip.success", var2[0]);
            } else {
                throw new cr("commands.unbanip.invalid");
            }
        } else {
            throw new cu("commands.unbanip.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, MinecraftServer.H().ag().f().c().keySet()) : null;
    }
}

