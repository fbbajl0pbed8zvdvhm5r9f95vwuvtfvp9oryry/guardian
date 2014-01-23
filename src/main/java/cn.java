import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.MinecraftServer;

public class cn extends v {
    @Override
    public String c() {
        return "whitelist";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.whitelist.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1) {
            if (var2[0].equals("on")) {
                MinecraftServer.H().ag().a(true);
                a(var1, "commands.whitelist.enabled");
                return;
            }

            if (var2[0].equals("off")) {
                MinecraftServer.H().ag().a(false);
                a(var1, "commands.whitelist.disabled");
                return;
            }

            if (var2[0].equals("list")) {
                var1.a(new gd("commands.whitelist.list", MinecraftServer.H().ag().h().size(), MinecraftServer.H().ag().m().length));
                Set var3 = MinecraftServer.H().ag().h();
                var1.a(new gc(a(var3.toArray(new String[var3.size()]))));
                return;
            }

            if (var2[0].equals("add")) {
                if (var2.length < 2) {
                    throw new cu("commands.whitelist.add.usage");
                }

                MinecraftServer.H().ag().f(var2[1]);
                a(var1, "commands.whitelist.add.success", var2[1]);
                return;
            }

            if (var2[0].equals("remove")) {
                if (var2.length < 2) {
                    throw new cu("commands.whitelist.remove.usage");
                }

                MinecraftServer.H().ag().g(var2[1]);
                a(var1, "commands.whitelist.remove.success", var2[1]);
                return;
            }

            if (var2[0].equals("reload")) {
                MinecraftServer.H().ag().j();
                a(var1, "commands.whitelist.reloaded");
                return;
            }
        }

        throw new cu("commands.whitelist.usage");
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, "on", "off", "list", "add", "remove", "reload");
        }

        if (var2.length == 2) {
            if (var2[0].equals("add")) {
                String[] var3 = MinecraftServer.H().ag().m();
                ArrayList var4 = Lists.newArrayList();
                String var5 = var2[var2.length - 1];

                for (String var9 : var3) {
                    if (a(var5, var9) && !MinecraftServer.H().ag().h().contains(var9)) {
                        var4.add(var9);
                    }
                }

                return var4;
            }

            if (var2[0].equals("remove")) {
                return a(var2, MinecraftServer.H().ag().h());
            }
        }

        return null;
    }
}

